package com.sanchez.microservicios_usuarios.app.usuarios.exceptions;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
