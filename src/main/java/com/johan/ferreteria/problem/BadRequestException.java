package com.johan.ferreteria.problem;

/**
 * Excepciíon usada mas que nada cuando se va a crear un usuario con roles no permitidos, ya sean por reglas
 * de negocio o porque no existen.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
