package com.sanchez.microservicios_usuarios.app.usuarios.Services;

import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.DuplicateResourceException;
import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.NotFoundException;
import com.sanchez.microservicios_usuarios.app.usuarios.models.mappers.MapperStudent;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import com.sanchez.microservicios_usuarios.app.usuarios.repositories.StudentRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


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
                .map(MapperStudent::toResponse);

    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {

        return studentRepository.findById(id)
                .map(MapperStudent::toResponse)
                .orElseThrow(() -> notFoundId(id));

    }

    @Override
    public List<StudentResponse> createAll(List<StudentRequest> requests) {
        // 1. Normalized emails, in the same order as the list
        List<String> emails = requests.stream()
                .map(r -> MapperStudent.normalizeEmail(r.email()))
                .toList();

        // 2. Duplicates within the list itself
        Set<String> seen = new HashSet<>();
        Set<String> repeatedInRequest = emails.stream()
                .filter(e -> !seen.add(e))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (!repeatedInRequest.isEmpty()) {
            throw new DuplicateResourceException(
                    "Repeated emails in the application: " + String.join(", ", repeatedInRequest));
        }

        // 3. Duplicates against the database (a single query)
        List<String> existing = studentRepository.findExistingEmails(emails);
        if (!existing.isEmpty()) {
            throw new DuplicateResourceException(
                    "There are already students with the email addresses: " + String.join(", ", existing));
        }

        // 4. Save all
        List<Student> entities = requests.stream()
                .map(MapperStudent::toEntity)
                .toList();

        return studentRepository.saveAll(entities).stream()
                .map(MapperStudent::toResponse)
                .toList();
    }


    @Override
    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {

        Student studentUpdate = studentRepository.findById(id)
                .orElseThrow(() -> notFoundId(id));

        String email = MapperStudent.normalizeEmail(request.email());

        if (studentRepository.existsByEmailAndIdNot(email, id)) {

            throw duplicatedEmail(email);

        }

        studentUpdate.setName(request.name());
        studentUpdate.setLastName(request.lastName());
        studentUpdate.setEmail(request.email());

        return MapperStudent.toResponse(studentRepository.save(studentUpdate));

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
        return new NotFoundException("Student with " + id + " no found");
    }

    private DuplicateResourceException duplicatedEmail(String email) {
        return new DuplicateResourceException("A student with that email already exists " + email);
    }
}
