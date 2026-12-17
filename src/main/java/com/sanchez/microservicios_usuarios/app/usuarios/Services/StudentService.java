package com.sanchez.microservicios_usuarios.app.usuarios.Services;

import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;



public interface StudentService {
    Page<StudentResponse> findAll(Pageable pageable);
    StudentResponse findById(Long id);
    StudentResponse create(StudentRequest request);
    StudentResponse update(Long id, StudentRequest request);
    void deleteById(Long id);
}
