package com.kioscopay.dto;

import com.kioscopay.entity.DetalleVenta;

import java.math.BigDecimal;

public record DetalleVentaResponse(Long idProducto, String producto, int cantidad, BigDecimal precioUnitario,
                                   BigDecimal subtotal, boolean esSaludable) {

    public static DetalleVentaResponse from(DetalleVenta d) {
        return new DetalleVentaResponse(d.getProducto().getIdProducto(), d.getProducto().getNombre(), d.getCantidad(),
                d.getPrecioUnitario(), d.getSubtotal(), d.getProducto().isEsSaludable());
    }
}
