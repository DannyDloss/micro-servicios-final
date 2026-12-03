package com.universidad.academic.exception;

import org.springframework.http.HttpStatus;

public class PerfilEstudianteException extends RuntimeException {

    private final HttpStatus estado;

    public PerfilEstudianteException(String mensaje, HttpStatus estado) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
