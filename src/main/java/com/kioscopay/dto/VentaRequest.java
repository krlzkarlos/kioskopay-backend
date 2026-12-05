package com.kioscopay.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record VentaRequest(
        @NotBlank(message = "El código del alumno es obligatorio") String codigoAlumno,
        @NotEmpty(message = "La venta debe tener al menos un producto") List<@Valid ItemVentaRequest> items) {
}
