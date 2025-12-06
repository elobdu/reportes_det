package com.ob.erp.utils;

import java.nio.charset.StandardCharsets;

/**
 * Utilidad para convertir y limpiar archivos CSV
 */
public class CsvConverter {

    /**
     * Convierte array de bytes a String UTF-8
     */
    public static String bytesToString(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Convierte String a array de bytes UTF-8
     */
    public static byte[] stringToBytes(String str) {
        if (str == null || str.isEmpty()) {
            return new byte[0];
        }
        return str.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Limpia comas repetidas en CSV
     * Ejemplo: "a,,,b" -> "a,b"
     */
    public static String limpiarComasRepetidas(String textoCsv) {
        if (textoCsv == null || textoCsv.isEmpty()) {
            return "";
        }

        // Reemplazar 2 o más comas consecutivas por una sola coma
        return textoCsv.replaceAll(",{2,}", ",");
    }

    /**
     * Limpia líneas vacías en CSV
     */
    public static String limpiarLineasVacias(String textoCsv) {
        if (textoCsv == null || textoCsv.isEmpty()) {
            return "";
        }

        // Reemplazar múltiples saltos de línea por uno solo
        return textoCsv.replaceAll("(\r?\n){2,}", "\n");
    }

    /**
     * Limpieza completa de CSV
     */
    public static String limpiarCsv(String textoCsv) {
        if (textoCsv == null || textoCsv.isEmpty()) {
            return "";
        }

        String resultado = textoCsv;

        // Limpiar comas repetidas
        resultado = limpiarComasRepetidas(resultado);

        // Limpiar líneas vacías
        resultado = limpiarLineasVacias(resultado);

        // Trim general
        resultado = resultado.trim();

        return resultado;
    }
}