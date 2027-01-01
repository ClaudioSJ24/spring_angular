package com.sanchez.microservicios_usuarios.app.usuarios.models.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank @Size(max = 100) String name,
        @NotEmpty(message = "{student.last_name.notempty}") @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 150) String email
) {}
