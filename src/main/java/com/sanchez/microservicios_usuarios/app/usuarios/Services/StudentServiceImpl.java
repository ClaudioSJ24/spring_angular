package com.sanchez.microservicios_usuarios.app.usuarios.Services;

import com.sanchez.microservicios_usuarios.app.usuarios.models.Mappers;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentDto;
import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import com.sanchez.microservicios_usuarios.app.usuarios.repositories.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDto> findAll() {

        return this.studentRepository.findAll()
                .stream()
                .map(Mappers::toStudentDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StudentDto> findById(Long id) {
        return  this.studentRepository.findById(id).map(Mappers::toStudentDto);
    }

    @Override
    @Transactional
    public StudentDto create(StudentDto studentDto) {

        return  Mappers.toStudentDto(this.studentRepository.save(Mappers.toStudent(studentDto)));

    }

    @Override
    @Transactional
    public Optional<StudentDto> update(Long id, StudentDto dto) {
        return this.studentRepository.findById(id)
                .map(student -> {
                    student.setName(dto.name());
                    student.setLastName(dto.lastName());
                    student.setEmail(dto.email());
                    //saveAndFlush validar con save
                    //return Mappers.toStudentDto(this.studentRepository.saveAndFlush(student));
                    return Mappers.toStudentDto(this.studentRepository.save(student));
                });
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        if (!studentRepository.existsById(id)) {
            return false;
        }
        studentRepository.deleteById(id);
        return true;
    }
}
