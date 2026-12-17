package com.sanchez.microservicios_usuarios.app.usuarios.repositories;

import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    @Query("SELECT s.email FROM Student s WHERE s.email IN :emails")
    List<String> findExistingEmails(@Param("emails") Collection<String> emails);
}
