package com.sanchez.microservicios_usuarios.app.usuarios.controllers;

import com.sanchez.microservicios_usuarios.app.usuarios.Services.StudentService;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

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

    @PostMapping()
    public ResponseEntity<List<StudentResponse>> createStudents(
            @RequestBody
            @Size(min = 1, max = 100, message = "The list must contain between 1 and 100 students.")
            List<@Valid StudentRequest> requests) {

        List<StudentResponse> created = studentService.createAll(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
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
