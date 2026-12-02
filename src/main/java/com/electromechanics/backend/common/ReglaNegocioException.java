package com.electromechanics.backend.common;

import org.springframework.http.HttpStatus;

/** Se lanza cuando una operacion no cumple una regla del negocio (HTTP 409). */
public class ReglaNegocioException extends ApiException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
