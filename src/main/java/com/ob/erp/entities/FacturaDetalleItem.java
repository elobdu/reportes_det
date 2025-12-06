package com.ob.erp.entities;

import java.io.Serializable;
import java.math.BigDecimal;
// Se asume que esta clase existe y define la estructura del detalle del SP

/**
 * Entidad que representa un item del detalle de la factura
 * Compatible con JasperReports (Java Bean)
 */
public class FacturaDetalleItem implements Serializable {

    private static final long serialVersionUID = 1L;

    // Propiedades mapeadas a las columnas del Stored Procedure
    private Integer item;
    private BigDecimal cantidadItem;
    private String unidadItem;
    private String codigoItem;
    private String descripcionItem;
    private BigDecimal precioUnidadItem;
    private BigDecimal descuentoItem;
    private BigDecimal itemVentasNoSujetas;
    private BigDecimal itemVentasExentas;
    private BigDecimal itemVentasGravadas;
    private BigDecimal impuestoItem;

    // Constructor vacío (requerido para Java Beans)
    public FacturaDetalleItem() {
    }

    // Constructor completo (opcional)
    public FacturaDetalleItem(Integer item, BigDecimal cantidadItem, String unidadItem,
                              String codigoItem, String descripcionItem,
                              BigDecimal precioUnidadItem, BigDecimal descuentoItem,
                              BigDecimal itemVentasNoSujetas, BigDecimal itemVentasExentas,
                              BigDecimal itemVentasGravadas, BigDecimal impuestoItem) {
        this.item = item;
        this.cantidadItem = cantidadItem;
        this.unidadItem = unidadItem;
        this.codigoItem = codigoItem;
        this.descripcionItem = descripcionItem;
        this.precioUnidadItem = precioUnidadItem;
        this.descuentoItem = descuentoItem;
        this.itemVentasNoSujetas = itemVentasNoSujetas;
        this.itemVentasExentas = itemVentasExentas;
        this.itemVentasGravadas = itemVentasGravadas;
        this.impuestoItem = impuestoItem;
    }

    // Getters y Setters
    public Integer getItem() {
        return item;
    }

    public void setItem(Integer item) {
        this.item = item;
    }

    public BigDecimal getCantidadItem() {
        return cantidadItem;
    }

    public void setCantidadItem(BigDecimal cantidadItem) {
        this.cantidadItem = cantidadItem;
    }

    public String getUnidadItem() {
        return unidadItem;
    }

    public void setUnidadItem(String unidadItem) {
        this.unidadItem = unidadItem;
    }

    public String getCodigoItem() {
        return codigoItem;
    }

    public void setCodigoItem(String codigoItem) {
        this.codigoItem = codigoItem;
    }

    public String getDescripcionItem() {
        return descripcionItem;
    }

    public void setDescripcionItem(String descripcionItem) {
        this.descripcionItem = descripcionItem;
    }

    public BigDecimal getPrecioUnidadItem() {
        return precioUnidadItem;
    }

    public void setPrecioUnidadItem(BigDecimal precioUnidadItem) {
        this.precioUnidadItem = precioUnidadItem;
    }

    public BigDecimal getDescuentoItem() {
        return descuentoItem;
    }

    public void setDescuentoItem(BigDecimal descuentoItem) {
        this.descuentoItem = descuentoItem;
    }

    public BigDecimal getItemVentasNoSujetas() {
        return itemVentasNoSujetas;
    }

    public void setItemVentasNoSujetas(BigDecimal itemVentasNoSujetas) {
        this.itemVentasNoSujetas = itemVentasNoSujetas;
    }

    public BigDecimal getItemVentasExentas() {
        return itemVentasExentas;
    }

    public void setItemVentasExentas(BigDecimal itemVentasExentas) {
        this.itemVentasExentas = itemVentasExentas;
    }

    public BigDecimal getItemVentasGravadas() {
        return itemVentasGravadas;
    }

    public void setItemVentasGravadas(BigDecimal itemVentasGravadas) {
        this.itemVentasGravadas = itemVentasGravadas;
    }

    public BigDecimal getImpuestoItem() {
        return impuestoItem;
    }

    public void setImpuestoItem(BigDecimal impuestoItem) {
        this.impuestoItem = impuestoItem;
    }

    // Métodos útiles

    @Override
    public String toString() {
        return "FacturaDetalleItem{" +
                "item=" + item +
                ", cantidad=" + cantidadItem +
                ", codigo='" + codigoItem + '\'' +
                ", descripcion='" + descripcionItem + '\'' +
                ", precio=" + precioUnidadItem +
                ", gravadas=" + itemVentasGravadas +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FacturaDetalleItem that = (FacturaDetalleItem) o;
        return item != null && item.equals(that.item);
    }

    @Override
    public int hashCode() {
        return item != null ? item.hashCode() : 0;
    }
}