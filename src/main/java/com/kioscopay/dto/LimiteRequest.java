package com.kioscopay.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** El rango del límite (S/ 1.00 a S/ 50.00) se valida en la capa de negocio. */
public record LimiteRequest(@NotNull(message = "El límite diario es obligatorio") BigDecimal limiteDiario) {
}
