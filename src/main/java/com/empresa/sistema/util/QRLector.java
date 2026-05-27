package com.empresa.sistema.util;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;

public final class QRLector {

    private QRLector() {
    }

    public static Optional<String> leerDesdeImagen(BufferedImage imagen) {
        try {
            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            Result resultado = new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(imagen))), hints);
            return Optional.ofNullable(resultado.getText());
        } catch (NotFoundException ex) {
            return Optional.empty();
        }
    }

    public static Optional<String> leerDesdeArchivo(Path archivo) {
        try {
            BufferedImage imagen = ImageIO.read(archivo.toFile());
            if (imagen == null) {
                return Optional.empty();
            }
            return leerDesdeImagen(imagen);
        } catch (IOException ex) {
            return Optional.empty();
        }
    }
}