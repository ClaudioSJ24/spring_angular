package com.sanchez.microservicios_usuarios.app.usuarios.models.mappers;

import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;

public final class MapperStudent {

     public static StudentResponse toResponse(Student student){

        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getLastName(),
                student.getEmail(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }

    public static Student toEntity(StudentRequest dto) {
        // id and dates are controlled by the server
        return new Student(
                dto.name(),
                dto.lastName(),
                dto.email()
                );
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

}
