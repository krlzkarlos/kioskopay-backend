package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 400: datos de la solicitud inválidos (por ejemplo, rango de fechas). */
public class SolicitudInvalidaException extends NegocioException {

    public SolicitudInvalidaException(String mensaje) {
        super(HttpStatus.BAD_REQUEST, mensaje);
    }
}
