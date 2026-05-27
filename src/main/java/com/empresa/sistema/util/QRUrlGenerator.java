package com.empresa.sistema.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class QRUrlGenerator {

    private QRUrlGenerator() {}

    public static String buildSignedUrl(String host, int port, String cedula, String secret) {
        long ts = System.currentTimeMillis() / 1000L;
        String payload = cedula + "|" + ts;
        String hmac = HmacUtil.hmacSha256Hex(payload, secret);
        String q = String.format("http://%s:%d/picar?c=%s&t=%d&h=%s", host, port, urlEncode(cedula), ts, hmac);
        return q;
    }

    private static String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
