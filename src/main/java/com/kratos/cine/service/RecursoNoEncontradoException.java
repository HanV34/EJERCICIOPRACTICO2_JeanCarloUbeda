package com.kratos.cine.service;

/**
 * Se lanza cuando no existe el registro solicitado o cuando
 * el usuario no es su titular (para no revelar reservas ajenas).
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
