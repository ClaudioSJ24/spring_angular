package com.sanchez.microservicios_usuarios.app.usuarios.repositories;

import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
}
