package com.ob.erp.services;

import com.ob.erp.entities.FacturaDetalleItem;
import com.ob.erp.facades.FacturaDataService;
import com.ob.erp.utils.CsvConverter;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.ooxml.JRDocxExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.*;

import java.io.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ReporteServiceImpl implements ReporteService {

    private final FacturaDataService dataService = new FacturaDataService();
    private static final String REPORT_FS_DIR = "/opt/Reportes/";

    @Override
    public byte[] generarReporte(String type, String fileName, Integer idFactura) throws Exception {
        try {
            System.out.println("🔍 Obteniendo datos para factura ID: " + idFactura);

            Map<String, Object> parameters = dataService.obtenerParametrosEncabezado(idFactura, fileName);
            List<FacturaDetalleItem> detalleList = dataService.obtenerDetalleLista(idFactura, fileName);

            if (parameters == null || parameters.isEmpty()) {
                throw new Exception("No se encontraron parámetros para factura ID: " + idFactura);
            }

            if (detalleList == null || detalleList.isEmpty()) {
                System.out.println("   ⚠️ No hay detalle (puede ser normal)");
            }

            return generarReporteBytes(type, fileName, parameters, detalleList);

        } catch (SQLException e) {
            throw new Exception("Error BD: " + e.getMessage(), e);
        }
    }

    private byte[] generarReporteBytes(String type, String fileName,
                                       Map<String, Object> parameters,
                                       List<FacturaDetalleItem> detalleList) throws Exception {

        Thread currentThread = Thread.currentThread();
        ClassLoader originalCL = currentThread.getContextClassLoader();

        try {
            currentThread.setContextClassLoader(this.getClass().getClassLoader());

            // BUSCAR JRXML
            String jrxmlFileName = fileName + ".jrxml";
            InputStream inputStream = null;
            String ubicacion = "";

            // 1. Intentar en CLASSPATH (dentro del JAR)
            inputStream = getClass().getClassLoader().getResourceAsStream(jrxmlFileName);
            if (inputStream != null) {
                ubicacion = "classpath:/" + jrxmlFileName;
                System.out.println("📂 JRXML encontrado en: " + ubicacion);
            } else {
                // 2. Fallback: filesystem /opt/Reportes/
                File fsFile = new File(REPORT_FS_DIR + jrxmlFileName);
                if (fsFile.exists()) {
                    inputStream = new FileInputStream(fsFile);
                    ubicacion = fsFile.getAbsolutePath();
                    System.out.println("📂 JRXML encontrado en: " + ubicacion);
                } else {
                    throw new FileNotFoundException("JRXML no encontrado: " + jrxmlFileName +
                            "\nBuscado en: classpath y " + REPORT_FS_DIR);
                }
            }

            // COMPILAR
            System.out.println("⚙️ Compilando reporte...");
            JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);

            // LLENAR
            JRDataSource dataSource = new JRBeanCollectionDataSource(detalleList);
            System.out.println("✏️ Llenando reporte...");
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

            // EXPORTAR
            System.out.println("📦 Exportando a: " + type.toUpperCase());
            byte[] result;

            switch (type.toLowerCase()) {
                case "pdf":
                    result = JasperExportManager.exportReportToPdf(jasperPrint);
                    break;
                case "docx":
                    result = exportToDocx(jasperPrint);
                    break;
                case "xlsx":
                    result = exportToXlsx(jasperPrint);
                    break;
                case "csv":
                    result = exportToCsv(jasperPrint);
                    String limpio = CsvConverter.limpiarCsv(CsvConverter.bytesToString(result));
                    result = CsvConverter.stringToBytes(limpio);
                    break;
                default:
                    result = JasperExportManager.exportReportToPdf(jasperPrint);
            }

            System.out.println("🎉 Exportación OK: " + result.length + " bytes");
            return result;

        } catch (JRException e) {
            System.err.println("❌ Error JasperReports: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("   Causa: " + e.getCause().getMessage());
                e.getCause().printStackTrace();
            }
            throw new Exception("Error generando reporte: " + e.getMessage(), e);
        } finally {
            currentThread.setContextClassLoader(originalCL);
        }
    }

    private byte[] exportToDocx(JasperPrint jasperPrint) throws JRException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JRDocxExporter exporter = new JRDocxExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
        exporter.setConfiguration(new SimpleDocxReportConfiguration());
        exporter.exportReport();
        return out.toByteArray();
    }

    private byte[] exportToXlsx(JasperPrint jasperPrint) throws JRException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JRXlsxExporter exporter = new JRXlsxExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
        SimpleXlsxReportConfiguration config = new SimpleXlsxReportConfiguration();
        config.setDetectCellType(true);
        exporter.setConfiguration(config);
        exporter.exportReport();
        return out.toByteArray();
    }

    private byte[] exportToCsv(JasperPrint jasperPrint) throws JRException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JRCsvExporter exporter = new JRCsvExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleWriterExporterOutput(out));
        SimpleCsvExporterConfiguration config = new SimpleCsvExporterConfiguration();
        config.setRecordDelimiter("\n");
        exporter.setConfiguration(config);
        exporter.exportReport();
        return out.toByteArray();
    }
}