package com.kioscopay.dto;

/** Enviar solo uno: idProducto o idCategoria. */
public record RestriccionRequest(Long idProducto, Integer idCategoria) {
}
