package com.kioscopay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(@NotBlank(message = "El nombre es obligatorio") @Size(max = 50) String nombre) {
}
