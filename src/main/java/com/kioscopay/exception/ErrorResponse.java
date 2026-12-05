package com.kioscopay.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de error de la API (backend y frontend lo interpretan igual). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(LocalDateTime fecha, int estado, String error, String mensaje, String ruta,
                            Map<String, String> detalles) {

    public static ErrorResponse of(int estado, String error, String mensaje, String ruta) {
        return new ErrorResponse(LocalDateTime.now(), estado, error, mensaje, ruta, null);
    }

    public static ErrorResponse of(int estado, String error, String mensaje, String ruta, Map<String, String> detalles) {
        return new ErrorResponse(LocalDateTime.now(), estado, error, mensaje, ruta, detalles);
    }
}
