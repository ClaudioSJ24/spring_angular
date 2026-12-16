package com.sanchez.microservicios_usuarios.app.usuarios.models;

import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentDto;
import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;

public final class Mappers {

     public static StudentDto toStudentDto(Student student){

        return new StudentDto(
                student.getId(),
                student.getName(),
                student.getLastName(),
                student.getEmail(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }

    public static Student toStudent(StudentDto dto) {
        // id y fechas los controla el servidor
        return new Student(null,
                dto.name(),
                dto.lastName(),
                dto.email(),
                null,
                null);
    }

}
