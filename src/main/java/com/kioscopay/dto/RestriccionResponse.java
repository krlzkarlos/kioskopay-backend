package com.kioscopay.dto;

import com.kioscopay.entity.Restriccion;

public record RestriccionResponse(Long idRestriccion, String tipo, Long idProducto, Integer idCategoria, String nombre) {

    public static RestriccionResponse from(Restriccion r) {
        if (r.getProducto() != null) {
            return new RestriccionResponse(r.getIdRestriccion(), "PRODUCTO", r.getProducto().getIdProducto(), null, r.getProducto().getNombre());
        }
        return new RestriccionResponse(r.getIdRestriccion(), "CATEGORIA", null, r.getCategoria().getIdCategoria(), r.getCategoria().getNombre());
    }
}
