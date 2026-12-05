package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 404: alumno, producto, venta, billetera o categoría inexistente. */
public class RecursoNoEncontradoException extends NegocioException {

    public RecursoNoEncontradoException(String mensaje) {
        super(HttpStatus.NOT_FOUND, mensaje);
    }
}
