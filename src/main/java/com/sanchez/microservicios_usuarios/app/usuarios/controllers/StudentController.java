package com.sanchez.microservicios_usuarios.app.usuarios.controllers;

import com.sanchez.microservicios_usuarios.app.usuarios.Services.StudentService;
import com.sanchez.microservicios_usuarios.app.usuarios.models.Mappers;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentDto;
import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ResponseEntity<?> getAllStudents( @RequestBody StudentDto studentDto){

        return ResponseEntity.ok().body(this.studentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getByIdStudent(@PathVariable Long id){

        return studentService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<StudentDto> createStudent(@RequestBody StudentDto studentDto){

        StudentDto created = studentService.create(studentDto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);

    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @RequestBody StudentDto studentDto){

        return studentService.update(id, studentDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteByIdStudent(@PathVariable Long id){

        return studentService.deleteById(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();

    }




}
