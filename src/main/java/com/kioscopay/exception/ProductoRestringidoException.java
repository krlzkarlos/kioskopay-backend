package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 422: algún producto está bloqueado para el alumno. */
public class ProductoRestringidoException extends NegocioException {

    public ProductoRestringidoException(String mensaje) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }
}
