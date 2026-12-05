package com.kioscopay.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotNull(message = "La categoría es obligatoria") Integer idCategoria,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre,
        @NotNull(message = "El precio es obligatorio") @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0") BigDecimal precio,
        @NotNull(message = "El stock es obligatorio") @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,
        @NotNull(message = "Los octógonos son obligatorios") @Min(value = 0, message = "Mínimo 0 octógonos") @Max(value = 4, message = "Máximo 4 octógonos") Integer octogonos) {
}
