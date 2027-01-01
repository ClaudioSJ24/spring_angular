/**
 Con endpoints funcionales, el router define las rutas y el handler procesa cada petición. Reemplazan a StudentController.
 El servicio y el repositorio no cambian.
package com.sanchez.microservicios_usuarios.app.usuarios.controllers;

import com.sanchez.microservicios_usuarios.app.usuarios.Services.StudentService;
import com.sanchez.microservicio_commons.app.commons.models.dto.StudentRequest;
import com.sanchez.microservicio_commons.app.commons.models.dto.StudentResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }
    @GetMapping
    public Mono<ResponseEntity<Page<StudentResponse>>> getAll(
            @PageableDefault(size = 4, sort = "id") Pageable pageable) {
        return studentService.findAll(pageable)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<StudentResponse>> getById(@PathVariable Long id) {
        return studentService.findById(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping
    public Mono<ResponseEntity<List<StudentResponse>>> create(
            @RequestBody
            @Size(min = 1, max = 10, message = "The list must have between 1 and 4 students")
            List<@Valid StudentRequest> requests) {
        return studentService.createAll(requests)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created));
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<StudentResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> delete(@PathVariable Long id) {
        return studentService.deleteById(id)
                .then(Mono.just(ResponseEntity.noContent().build()));
    }

}
*
        */
