package com.electromechanics.backend.common;

import org.springframework.http.HttpStatus;

/** Se lanza cuando el RUT o la contrasena no son correctos (HTTP 401). */
public class CredencialesInvalidasException extends ApiException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.UNAUTHORIZED;
    }
}
