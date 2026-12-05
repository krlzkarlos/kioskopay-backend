package com.kioscopay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** El rango del monto (S/ 5.00 a S/ 300.00) se valida en la capa de negocio. */
public record RecargaRequest(
        @NotNull(message = "El monto es obligatorio") BigDecimal monto,
        @NotBlank(message = "El medio de pago es obligatorio") String medioPago) {
}
