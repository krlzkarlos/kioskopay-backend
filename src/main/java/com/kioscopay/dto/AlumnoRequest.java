package com.kioscopay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AlumnoRequest(
        @NotBlank(message = "Los nombres son obligatorios") @Size(max = 80) String nombres,
        @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 80) String apellidos,
        @NotBlank(message = "El grado es obligatorio") @Size(max = 20) String grado,
        @NotBlank(message = "La sección es obligatoria") @Pattern(regexp = "[A-Za-z]", message = "La sección debe ser una letra") String seccion) {
}
