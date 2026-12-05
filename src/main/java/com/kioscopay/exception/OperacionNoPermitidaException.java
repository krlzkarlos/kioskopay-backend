package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 422: operación que incumple una regla de negocio. */
public class OperacionNoPermitidaException extends NegocioException {

    public OperacionNoPermitidaException(String mensaje) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }
}
