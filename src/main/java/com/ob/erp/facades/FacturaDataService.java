package com.ob.erp.facades;

import com.ob.erp.entities.FacturaDetalleItem;
import com.ob.erp.utils.QRCodeGenerator;

import java.io.File;
import java.sql.*;
import java.util.*;

public class FacturaDataService {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/dboberp_prev?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "DebianLinux2014";
    private static final String QR_BASE_URL = "https://dte.mh.gob.sv/qr?id=";
    private static final String QR_TEMP_DIR = System.getProperty("java.io.tmpdir") + "/qr_facturas/";

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Error al cargar driver JDBC: " + e.getMessage());
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public Map<String, Object> obtenerParametrosEncabezado(Integer facturaId, String nombreReporte) throws SQLException {
        Map<String, Object> parameters = new HashMap<>();

        // Seleccionar SP según tipo de reporte
        String spNombre = nombreReporte.equals("FacturaCreditoFiscal")
                ? "ObtenerEncabezadoFacturaCreditoFiscal"
                : "ObtenerEncabezadoFacturaConsumidorFinal";

        String sql = "{CALL " + spNombre + "(?)}";
        System.out.println("   ⚙️ SP Encabezado: " + spNombre);

        try (Connection conn = getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setInt(1, facturaId);

            try (ResultSet rs = cstmt.executeQuery()) {
                if (rs.next()) {
                    ResultSetMetaData rsmd = rs.getMetaData();
                    int columnCount = rsmd.getColumnCount();

                    for (int i = 1; i <= columnCount; i++) {
                        String name = rsmd.getColumnLabel(i);
                        Object value = rs.getObject(i);
                        parameters.put(name, value);
                    }

                    System.out.println("   ✅ Parámetros: " + columnCount + " columnas");
                }
            }
        }

        // Generar QR
        String codigoGeneracion = (String) parameters.get("codigoGeneracion");

        if (codigoGeneracion != null && !codigoGeneracion.isEmpty()) {
            String qrUrl = QR_BASE_URL + codigoGeneracion;
            parameters.put("qr_url", qrUrl);

            try {
                File qrDir = new File(QR_TEMP_DIR);
                if (!qrDir.exists()) {
                    qrDir.mkdirs();
                }

                String qrFileName = "qr_factura_" + facturaId + ".png";
                String qrFilePath = QR_TEMP_DIR + qrFileName;

                QRCodeGenerator.generateQRCodeFile(qrUrl, qrFilePath);
                parameters.put("qr_image_path", qrFilePath);

                System.out.println("   ✅ QR generado: " + qrFilePath);

            } catch (Exception e) {
                System.err.println("   ⚠️ Error generando QR: " + e.getMessage());
            }
        }

        parameters.put("idFactura", facturaId);
        return parameters;
    }

    public List<FacturaDetalleItem> obtenerDetalleLista(Integer facturaId, String nombreReporte) throws SQLException {
        List<FacturaDetalleItem> listaDetalle = new ArrayList<>();

        String spNombre = nombreReporte.equals("FacturaCreditoFiscal")
                ? "ObtenerDetalleFacturaCreditoFiscal"
                : "ObtenerDetalleFacturaConsumidorFinal";

        String sql = "{CALL " + spNombre + "(?)}";
        System.out.println("   ⚙️ SP Detalle: " + spNombre);

        try (Connection conn = getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setInt(1, facturaId);

            try (ResultSet rs = cstmt.executeQuery()) {
                while (rs.next()) {
                    FacturaDetalleItem item = new FacturaDetalleItem();

                    item.setItem(rs.getInt("item"));
                    item.setCantidadItem(rs.getBigDecimal("cantidad_item"));
                    item.setUnidadItem(rs.getString("unidad_item"));
                    item.setCodigoItem(rs.getString("codigo_item"));
                    item.setDescripcionItem(rs.getString("descripcion_item"));
                    item.setPrecioUnidadItem(rs.getBigDecimal("precio_unidad_item"));
                    item.setDescuentoItem(rs.getBigDecimal("descuento_item"));
                    item.setItemVentasNoSujetas(rs.getBigDecimal("item_ventas_no_sujetas"));
                    item.setItemVentasExentas(rs.getBigDecimal("item_ventas_exentas"));
                    item.setItemVentasGravadas(rs.getBigDecimal("item_ventas_gravadas"));

                    listaDetalle.add(item);
                }

                System.out.println("   ✅ Items detalle: " + listaDetalle.size());
            }
        }

        return listaDetalle;
    }

    public static void limpiarQRTemporales() {
        try {
            File qrDir = new File(QR_TEMP_DIR);
            if (!qrDir.exists()) return;

            long oneHourAgo = System.currentTimeMillis() - (60 * 60 * 1000);
            int deletedCount = 0;

            File[] files = qrDir.listFiles();
            if (files == null) return;

            for (File file : files) {
                if (file.isFile() && file.getName().startsWith("qr_factura_") &&
                        file.lastModified() < oneHourAgo) {
                    if (file.delete()) deletedCount++;
                }
            }

            if (deletedCount > 0) {
                System.out.println("   ✅ " + deletedCount + " QR temporal(es) eliminado(s)");
            }
        } catch (Exception e) {
            System.err.println("   ⚠️ Error limpiando QR: " + e.getMessage());
        }
    }
}