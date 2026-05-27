package com.empresa.sistema.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public final class QRGenerador {

    private QRGenerador() {
    }

    public static BufferedImage generar(String contenido, int size) throws WriterException {
        QRCodeWriter writer = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, 1);
        BitMatrix matrix = writer.encode(contenido, BarcodeFormat.QR_CODE, size, size, hints);
        return MatrixToImageWriter.toBufferedImage(matrix);
    }

    public static Path guardarQr(String contenido, Path carpetaDestino) {
        try {
            if (Files.notExists(carpetaDestino)) {
                Files.createDirectories(carpetaDestino);
            }
            Path archivo = carpetaDestino.resolve(contenido + ".png");
            BufferedImage imagen = generar(contenido, 300);
            javax.imageio.ImageIO.write(imagen, "PNG", archivo.toFile());
            return archivo;
        } catch (IOException | WriterException ex) {
            throw new IllegalStateException("No se pudo generar el QR", ex);
        }
    }

    public static Path guardarQrConNombre(String contenido, Path carpetaDestino, String nombreArchivo) {
        try {
            if (Files.notExists(carpetaDestino)) {
                Files.createDirectories(carpetaDestino);
            }
            Path archivo = carpetaDestino.resolve(nombreArchivo);
            BufferedImage imagen = generar(contenido, 300);
            javax.imageio.ImageIO.write(imagen, "PNG", archivo.toFile());
            return archivo;
        } catch (IOException | WriterException ex) {
            throw new IllegalStateException("No se pudo generar el QR", ex);
        }
    }
}