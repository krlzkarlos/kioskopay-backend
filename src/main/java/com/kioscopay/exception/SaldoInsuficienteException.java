package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 422: el saldo no cubre el total de la venta. */
public class SaldoInsuficienteException extends NegocioException {

    public SaldoInsuficienteException(String mensaje) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }
}
