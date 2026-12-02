package com.electromechanics.backend.common;

import org.springframework.http.HttpStatus;

/**
 * Excepcion base de la API. Cada subclase define su propio codigo HTTP (polimorfismo):
 * el GlobalExceptionHandler solo llama a getStatus() sin preguntar el tipo concreto.
 */
public abstract class ApiException extends RuntimeException {

    protected ApiException(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus getStatus();
}
