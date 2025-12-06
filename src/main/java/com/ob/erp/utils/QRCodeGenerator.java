package com.ob.erp.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Utilidad para generar códigos QR usando ZXing directamente
 * Útil cuando las extensiones de JasperReports fallan
 */
public class QRCodeGenerator {

    private static final int DEFAULT_SIZE = 250;
    private static final int DEFAULT_COLOR = 0xFF000000; // Negro
    private static final int DEFAULT_BG_COLOR = 0xFFFFFFFF; // Blanco

    /**
     * Genera una imagen QR como array de bytes (PNG)
     *
     * @param text Texto o URL a codificar
     * @param size Tamaño del QR en píxeles
     * @return Array de bytes de la imagen PNG
     */
    public static byte[] generateQRCodeImage(String text, int size) throws WriterException, IOException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, size, size, hints);

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                image.setRGB(x, y, bitMatrix.get(x, y) ? DEFAULT_COLOR : DEFAULT_BG_COLOR);
            }
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        return baos.toByteArray();
    }

    /**
     * Genera QR con tamaño por defecto
     */
    public static byte[] generateQRCodeImage(String text) throws WriterException, IOException {
        return generateQRCodeImage(text, DEFAULT_SIZE);
    }

    /**
     * Genera QR y lo guarda en un archivo temporal
     * Retorna la ruta del archivo para usarlo en JasperReports
     */
    public static String generateQRCodeFile(String text, String outputPath) throws WriterException, IOException {
        byte[] qrImage = generateQRCodeImage(text);
        java.nio.file.Files.write(java.nio.file.Paths.get(outputPath), qrImage);
        return outputPath;
    }
}