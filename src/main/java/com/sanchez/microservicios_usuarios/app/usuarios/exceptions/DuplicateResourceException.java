package com.sanchez.microservicios_usuarios.app.usuarios.exceptions;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) { super(message); }
}
