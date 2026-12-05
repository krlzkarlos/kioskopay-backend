package com.kioscopay.dto;

import com.kioscopay.entity.Producto;

import java.math.BigDecimal;

public record ProductoResponse(Long idProducto, Integer idCategoria, String categoria, String nombre, BigDecimal precio,
                               int stock, int octogonos, boolean esSaludable, boolean activo) {

    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(p.getIdProducto(), p.getCategoria().getIdCategoria(), p.getCategoria().getNombre(),
                p.getNombre(), p.getPrecio(), p.getStock(), p.getOctogonos(), p.isEsSaludable(), p.isActivo());
    }
}
