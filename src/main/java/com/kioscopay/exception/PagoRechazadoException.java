package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 422: la pasarela de pagos rechazó la recarga. */
public class PagoRechazadoException extends NegocioException {

    public PagoRechazadoException(String mensaje) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }
}
