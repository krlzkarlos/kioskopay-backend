package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 409: correo, DNI, categoría o restricción ya registrados. */
public class RecursoDuplicadoException extends NegocioException {

    public RecursoDuplicadoException(String mensaje) {
        super(HttpStatus.CONFLICT, mensaje);
    }
}
