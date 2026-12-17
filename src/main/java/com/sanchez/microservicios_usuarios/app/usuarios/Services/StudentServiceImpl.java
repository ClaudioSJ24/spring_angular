package com.sanchez.microservicios_usuarios.app.usuarios.Services;

import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.DuplicateResourceException;
import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.NotFoundException;
import com.sanchez.microservicios_usuarios.app.usuarios.models.Mappers;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import com.sanchez.microservicios_usuarios.app.usuarios.repositories.StudentRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> findAll(Pageable pageable) {

        return studentRepository.findAll(pageable)
                .map(Mappers::toResponse);

    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {

        return studentRepository.findById(id)
                .map(Mappers::toResponse)
                .orElseThrow(() -> notFoundId(id));

    }

    @Override
    @Transactional
    public StudentResponse create(StudentRequest request) {

        String email = Mappers.normalizeEmail(request.email());

        if (studentRepository.existsByEmail(email)) {
            throw duplicatedEmail(email);
        }
        return Mappers.toResponse(studentRepository.save(Mappers.toEntity(request)));
    }

    @Override
    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {

        Student studentUpdate = studentRepository.findById(id)
                .orElseThrow(() -> notFoundId(id));

        String email = Mappers.normalizeEmail(request.email());

        if (studentRepository.existsByEmailAndIdNot(email, id)) {

            throw duplicatedEmail(email);

        }

        studentUpdate.setName(request.name());
        studentUpdate.setLastName(request.lastName());
        studentUpdate.setEmail(request.email());

        return Mappers.toResponse(studentRepository.save(studentUpdate));

        //Validate return Mappers.toResponse(studentRepository.saveAndFlush(student));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {

        if (!studentRepository.existsById(id)) {
            throw notFoundId(id);
        }
        studentRepository.deleteById(id);
    }


    private NotFoundException notFoundId(Long id) {
        return new NotFoundException("Student with" + id + " no found");
    }

    private DuplicateResourceException duplicatedEmail(String email) {
        return new DuplicateResourceException("A student with that email already exists " + email);
    }
}
