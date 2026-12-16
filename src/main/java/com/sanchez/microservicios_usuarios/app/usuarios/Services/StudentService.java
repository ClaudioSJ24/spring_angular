package com.sanchez.microservicios_usuarios.app.usuarios.Services;

import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentDto;


import java.util.List;
import java.util.Optional;

public interface StudentService {

    List<StudentDto> findAll();
    Optional<StudentDto> findById(Long id);
    StudentDto create(StudentDto studentDto);
    Optional<StudentDto> update(Long id, StudentDto studentDto);
    boolean deleteById(Long id);

}
