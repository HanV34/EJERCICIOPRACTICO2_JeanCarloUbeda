package com.kratos.cine.service;

/**
 * Se lanza cuando una operación incumple una regla del negocio
 * (cupo agotado, función iniciada, correo repetido, etc.).
 * El mensaje se muestra tal cual al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
