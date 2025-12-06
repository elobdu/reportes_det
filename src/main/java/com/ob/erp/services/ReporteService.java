package com.ob.erp.services;

/**
 * Interfaz para el servicio de generación de reportes
 * Versión standalone sin dependencias de Jakarta/JAX-RS
 */
public interface ReporteService {

    /**
     * Genera un reporte en el formato especificado
     *
     * @param type Tipo/formato del reporte (pdf, xlsx, docx, csv)
     * @param fileName Nombre del template JRXML (sin extensión)
     * @param idFactura ID de la factura a procesar
     * @return Array de bytes del reporte generado
     * @throws Exception Si ocurre algún error en la generación
     */
    byte[] generarReporte(String type, String fileName, Integer idFactura) throws Exception;
}