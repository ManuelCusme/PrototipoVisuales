package com.empresa.sistema;

import com.empresa.sistema.config.Conexion;
import com.empresa.sistema.config.InicializadorBaseDatos;
import com.empresa.sistema.modelo.Usuario;
import com.empresa.sistema.vista.admin.AdminFrame;
import com.empresa.sistema.vista.LoginFrame;
import java.awt.EventQueue;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Se mantiene el look and feel por defecto si no se puede aplicar el del sistema.
        }

        EventQueue.invokeLater(() -> {
            Conexion conexion = Conexion.getInstancia();
            if (!conexion.verificarConexion() && !InicializadorBaseDatos.inicializarSiHaceFalta()) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar a MySQL en:\n" + conexion.getUrl() + "\nVerifica XAMPP y la base de datos.",
                        "Error de conexion",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (Boolean.getBoolean("sistema.demoAutoLogin")) {
                Usuario usuarioDemo = new Usuario();
                usuarioDemo.setUsuCedula("0000000001");
                usuarioDemo.setUsuRol("ADMINISTRADOR");
                usuarioDemo.setUsuActivo(true);
                new AdminFrame(usuarioDemo).setVisible(true);
                return;
            }

            // Start QR HTTP server for mobile-initiated picado
            try {
                java.util.Properties props = new java.util.Properties();
                try (var in = Main.class.getClassLoader().getResourceAsStream("config.properties")) {
                    if (in != null) props.load(in);
                }
                int qrPort = Integer.parseInt(props.getProperty("qr.port", "8080"));
                String qrSecret = props.getProperty("qr.secret", "change_me_change_this");
                com.empresa.sistema.server.QRHttpServer.start(qrPort, qrSecret);
            } catch (Exception ex) {
                ex.printStackTrace(System.err);
                System.err.println("Warning: QR HTTP server could not start: " + ex.getMessage());
                // continue without mobile endpoint
            }

            new LoginFrame().setVisible(true);
        });
    }
}