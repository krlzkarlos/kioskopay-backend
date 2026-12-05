package com.kioscopay.dto;

import com.kioscopay.entity.Categoria;

public record CategoriaResponse(Integer idCategoria, String nombre, boolean activo) {

    public static CategoriaResponse from(Categoria c) {
        return new CategoriaResponse(c.getIdCategoria(), c.getNombre(), c.isActivo());
    }
}
