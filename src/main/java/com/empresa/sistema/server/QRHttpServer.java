package com.empresa.sistema.server;

import com.empresa.sistema.servicio.AsistenciaServicio;
import com.empresa.sistema.util.HmacUtil;
import com.empresa.sistema.config.Conexion;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.HashMap;

public final class QRHttpServer {

    private QRHttpServer() {}

    public static HttpServer start(int port, String secret) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/picar", new PicarHandler(secret));
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("QRHttpServer: started on port " + port);
        return server;
    }

    private static class PicarHandler implements HttpHandler {

        private final String secret;
        private final AsistenciaServicio servicio = new AsistenciaServicio();

        PicarHandler(String secret) {
            this.secret = secret;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response;
            int code = 200;
            try {
                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    code = 405;
                    response = json(false, "Method not allowed");
                } else {
                    URI uri = exchange.getRequestURI();
                    Map<String, String> q = queryToMap(uri.getRawQuery());
                    String c = q.get("c");
                    String t = q.get("t");
                    String h = q.get("h");
                    if (c == null || t == null || h == null) {
                        code = 400;
                        response = json(false, "Missing parameters");
                    } else {
                        long ts = Long.parseLong(t);
                        long now = Instant.now().getEpochSecond();
                        if (Math.abs(now - ts) > 300) { // 5 minutes
                            code = 400;
                            response = json(false, "Timestamp outside allowed window");
                        } else {
                            String expected = HmacUtil.hmacSha256Hex(c + "|" + t, secret);
                            if (!expected.equalsIgnoreCase(h)) {
                                code = 403;
                                response = json(false, "Invalid signature");
                            } else {
                                try {
                                    String mensaje = servicio.registrarPique(c, LocalDate.now(), LocalTime.now());
                                    response = json(true, mensaje);
                                } catch (Exception ex) {
                                    code = 500;
                                    response = json(false, ex.getMessage());
                                }
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                code = 500;
                response = json(false, ex.getMessage());
            }

            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(code, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        private static String json(boolean ok, String msg) {
            return String.format("{\"success\":%s,\"message\":\"%s\"}", ok ? "true" : "false", msg.replace("\"", "\\\""));
        }

        private static Map<String, String> queryToMap(String query) {
            Map<String, String> result = new HashMap<>();
            if (query == null || query.isEmpty()) return result;
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int idx = pair.indexOf("=");
                if (idx > 0 && idx < pair.length() - 1) {
                    String key = decode(pair.substring(0, idx));
                    String val = decode(pair.substring(idx + 1));
                    result.put(key, val);
                }
            }
            return result;
        }

        private static String decode(String s) {
            try {
                return java.net.URLDecoder.decode(s, StandardCharsets.UTF_8.name());
            } catch (Exception ex) {
                return s;
            }
        }
    }
}
