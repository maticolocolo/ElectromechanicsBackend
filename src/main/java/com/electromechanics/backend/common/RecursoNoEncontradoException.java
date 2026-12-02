package com.electromechanics.backend.common;

import org.springframework.http.HttpStatus;

/** Se lanza cuando se busca un registro que no existe (HTTP 404). */
public class RecursoNoEncontradoException extends ApiException {

    public RecursoNoEncontradoException(String recurso, Long id) {
        super(recurso + " con id " + id + " no existe");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
