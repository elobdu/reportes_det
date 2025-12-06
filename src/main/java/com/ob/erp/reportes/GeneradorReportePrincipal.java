package com.ob.erp.reportes;

import com.ob.erp.facades.FacturaDataService;
import com.ob.erp.services.ReporteServiceImpl;

import java.io.File;
import java.io.FileOutputStream;

public class GeneradorReportePrincipal {

    private static final String OUTPUT_PATH = "/opt/dte/";

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  GENERADOR DE REPORTES - QR MANUAL   ║");
        System.out.println("╚══════════════════════════════════════╝\n");

        // VALORES POR DEFECTO
        Integer facturaId = 61;
        String formato = "pdf";
        String tipoReporte = "CCF"; // CCF o FCF

        // PARSEAR ARGUMENTOS
        if (args.length >= 1) {
            try {
                facturaId = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("⚠️ ID inválido, usando: 61");
            }
        }

        if (args.length >= 2) {
            formato = args[1].toLowerCase();
            if (!formato.matches("pdf|xlsx|docx|csv")) {
                System.err.println("⚠️ Formato inválido, usando: pdf");
                formato = "pdf";
            }
        }

        if (args.length >= 3) {
            String alias = args[2].toUpperCase();
            if (alias.equals("CCF") || alias.equals("FCF")) {
                tipoReporte = alias;
            } else {
                System.err.println("⚠️ Tipo inválido (CCF/FCF), usando: CCF");
            }
        }

        // MAPEAR ALIAS A NOMBRE DE ARCHIVO
        String nombreReporte = tipoReporte.equals("CCF")
                ? "FacturaCreditoFiscal"
                : "FacturaConsumidorFinal";

        System.out.println("⚙️ Configuración:");
        System.out.println("   Factura ID: " + facturaId);
        System.out.println("   Formato: " + formato.toUpperCase());
        System.out.println("   Tipo: " + tipoReporte + " (" + nombreReporte + ")");
        System.out.println("══════════════════════════════════════\n");

        try {
            // Limpiar QR antiguos
            FacturaDataService.limpiarQRTemporales();

            // Generar reporte
            ReporteServiceImpl service = new ReporteServiceImpl();
            byte[] reporteBytes = service.generarReporte(formato, nombreReporte, facturaId);

            if (reporteBytes == null || reporteBytes.length == 0) {
                System.err.println("❌ Reporte vacío");
                System.exit(1);
            }

            // Guardar archivo
            File outputDir = new File(OUTPUT_PATH);
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }

            String fileName = tipoReporte + "_" + facturaId + "." + formato;
            File outputFile = new File(OUTPUT_PATH + fileName);

            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                fos.write(reporteBytes);
            }

            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║  ✅ REPORTE GENERADO EXITOSAMENTE   ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.println("📍 Archivo: " + outputFile.getAbsolutePath());
            System.out.println("📏 Tamaño: " + formatBytes(reporteBytes.length));
            System.out.println("══════════════════════════════════════\n");

        } catch (Exception e) {
            System.err.println("\n╔══════════════════════════════════════╗");
            System.err.println("║  ❌ ERROR EN LA GENERACIÓN           ║");
            System.err.println("╚══════════════════════════════════════╝");
            System.err.println("Tipo: " + e.getClass().getSimpleName());
            System.err.println("Mensaje: " + e.getMessage());
            System.err.println("\nStack trace:");
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), "KMGTPE".charAt(exp - 1));
    }
}