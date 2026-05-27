package com.empresa.sistema.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexion {

    private static final Conexion INSTANCIA = new Conexion();
    private final Properties propiedades = new Properties();
    private final String url;
    private final String usuario;
    private final String clave;
    private final String driver;

    private Conexion() {
        try (InputStream input = Conexion.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                propiedades.load(input);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer config.properties", ex);
        }

        url = propiedades.getProperty("db.url", "jdbc:mysql://localhost:3306/sistemaEmpleados");
        usuario = propiedades.getProperty("db.user", "root");
        clave = propiedades.getProperty("db.password", "");
        driver = propiedades.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("Driver JDBC no encontrado: " + driver, ex);
        }
    }

    public static Conexion getInstancia() {
        return INSTANCIA;
    }

    public Connection getConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    public String getUsuario() {
        return usuario;
    }

    public String getClave() {
        return clave;
    }

    public boolean verificarConexion() {
        try (Connection conexion = getConexion()) {
            return conexion.isValid(2);
        } catch (SQLException ex) {
            return false;
        }
    }

    public String getUrl() {
        return url;
    }
}