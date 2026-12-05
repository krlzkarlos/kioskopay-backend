package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 401: correo o contraseña incorrectos. */
public class CredencialesInvalidasException extends NegocioException {

    public CredencialesInvalidasException(String mensaje) {
        super(HttpStatus.UNAUTHORIZED, mensaje);
    }
}
