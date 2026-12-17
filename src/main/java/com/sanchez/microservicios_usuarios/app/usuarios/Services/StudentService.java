package com.sanchez.microservicios_usuarios.app.usuarios.Services;

import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface StudentService {
    Page<StudentResponse> findAll(Pageable pageable);

    StudentResponse findById(Long id);

   List<StudentResponse> createAll(List<StudentRequest> requests);

    StudentResponse update(Long id, StudentRequest request);

    void deleteById(Long id);
}
