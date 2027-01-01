package com.sanchez.microservicios_usuarios.app.usuarios.Services;


import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;

import java.util.List;


public interface StudentService {
    Mono<Page<StudentResponse>> findAll(Pageable pageable);
    Mono<StudentResponse> findById(Long id);
    Mono<List<StudentResponse>> createAll(List<StudentRequest> requests);
    Mono<StudentResponse> update(Long id, StudentRequest request);
    Mono<Void> deleteById(Long id);
}
