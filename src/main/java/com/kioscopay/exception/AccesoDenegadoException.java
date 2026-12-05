package com.kioscopay.exception;

import org.springframework.http.HttpStatus;

/** 403: el usuario no tiene permiso sobre el recurso. */
public class AccesoDenegadoException extends NegocioException {

    public AccesoDenegadoException(String mensaje) {
        super(HttpStatus.FORBIDDEN, mensaje);
    }
}
