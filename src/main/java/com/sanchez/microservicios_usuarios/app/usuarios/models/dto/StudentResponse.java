package com.sanchez.microservicios_usuarios.app.usuarios.models.dto;

import java.time.LocalDateTime;

public record StudentResponse(

         Long id,
         String name,
         String lastName,
         String email,
         LocalDateTime createdAt,
         LocalDateTime updatedAt
) {
}
