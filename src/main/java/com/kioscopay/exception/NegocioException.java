package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** Excepción base de las reglas de negocio: cada subclase define su código HTTP. */
public abstract class NegocioException extends RuntimeException {

    private final HttpStatus status;

    protected NegocioException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
