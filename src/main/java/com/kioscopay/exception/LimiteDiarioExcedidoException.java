package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 422: la venta supera el límite de gasto diario. */
public class LimiteDiarioExcedidoException extends NegocioException {

    public LimiteDiarioExcedidoException(String mensaje) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }
}
