package com.sanchez.microservicios_usuarios.app.usuarios.models.dto;

import jakarta.persistence.Column;

import java.time.LocalDateTime;

public record StudentDto(

         Long id,
         String name,
         String lastName,
         String email,
         LocalDateTime createdAt,
         LocalDateTime updatedAt
) {
}
