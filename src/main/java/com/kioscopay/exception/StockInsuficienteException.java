package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 422: no hay stock suficiente de un producto. */
public class StockInsuficienteException extends NegocioException {

    public StockInsuficienteException(String mensaje) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }
}
