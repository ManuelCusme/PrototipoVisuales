package com.empresa.sistema.tools;

import com.empresa.sistema.config.Conexion;
import com.empresa.sistema.util.QRGenerador;
import com.empresa.sistema.util.QRUrlGenerator;
import java.nio.file.Paths;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.file.Path;

public class QrDemoMain {
    public static void main(String[] args) throws Exception {
        String host = java.net.InetAddress.getLocalHost().getHostAddress();
        java.util.Properties props = new java.util.Properties();
        try (var in = QrDemoMain.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) props.load(in);
        }
        int port = Integer.parseInt(props.getProperty("qr.port", "8080"));
        String secret = props.getProperty("qr.secret", "change_me_change_this");
        String ced = args.length > 0 ? args[0] : "1712345678";
        String url = QRUrlGenerator.buildSignedUrl(host, port, ced, secret);
        System.out.println("Signed URL: " + url);
        String fileName = "qr_" + ced + ".png";
        Path p = QRGenerador.guardarQrConNombre(url, Paths.get("qr"), fileName);
        System.out.println("QR saved to: " + p.toAbsolutePath());
    }
}
