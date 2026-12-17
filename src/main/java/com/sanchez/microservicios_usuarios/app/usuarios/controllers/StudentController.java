package com.sanchez.microservicios_usuarios.app.usuarios.controllers;

import com.sanchez.microservicios_usuarios.app.usuarios.Services.StudentService;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ResponseEntity<?> getAllStudents(@PageableDefault(size = 2, sort = "id") Pageable pageable)
    {

        return ResponseEntity.ok().body(studentService.findAll(pageable));

    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getByIdStudent(@PathVariable Long id){

        return ResponseEntity.ofNullable(studentService.findById(id));

    }

    @PostMapping
    public ResponseEntity<?> createStudent(@Valid @RequestBody StudentRequest studentRequest){

        StudentResponse createdStudentResponse = studentService.create(studentRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdStudentResponse.id()).toUri();

        return ResponseEntity.created(location).body(createdStudentResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentRequest studentRequest){

        return ResponseEntity.ofNullable(studentService.update(id, studentRequest));

    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studentService.deleteById(id);
    }



}
