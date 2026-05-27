package com.empresa.sistema.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class InicializadorBaseDatos {

    private static final String URL_BASE = "jdbc:mysql://localhost:3306/";

    private InicializadorBaseDatos() {
    }

    public static boolean inicializarSiHaceFalta() {
        Conexion conexion = Conexion.getInstancia();
        if (conexion.verificarConexion()) {
            return true;
        }

        try {
            ejecutarScriptDesdeRecurso("/sql/schema.sql", conexion);
            return conexion.verificarConexion();
        } catch (SQLException | IOException ex) {
            return false;
        }
    }

    private static void ejecutarScriptDesdeRecurso(String recurso, Conexion conexion) throws SQLException, IOException {
        try (Connection conn = DriverManager.getConnection(URL_BASE, conexion.getUsuario(), conexion.getClave());
             Statement statement = conn.createStatement();
             InputStream input = InicializadorBaseDatos.class.getResourceAsStream(recurso)) {

            if (input == null) {
                throw new IOException("No se encontro el recurso SQL: " + recurso);
            }

            List<String> sentencias = leerSentencias(input);
            for (String sentencia : sentencias) {
                statement.execute(sentencia);
            }
        }
    }

    private static List<String> leerSentencias(InputStream input) throws IOException {
        List<String> sentencias = new ArrayList<>();
        StringBuilder acumulador = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (limpia.startsWith("--") || limpia.isEmpty()) {
                    continue;
                }
                acumulador.append(linea).append('\n');
            }
        }

        for (String parte : acumulador.toString().split(";")) {
            String sentencia = parte.trim();
            if (!sentencia.isEmpty()) {
                sentencias.add(sentencia);
            }
        }

        return sentencias;
    }
}