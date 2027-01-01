package com.sanchez.microservicios_usuarios.app.usuarios.repositories;

import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface StudentRepository extends R2dbcRepository<Student, Long> {

    Flux<Student> findAllBy(Pageable pageable);

    Mono<Boolean> existsByEmailAndIdNot(String email, Long id);

    @Query("SELECT email FROM students WHERE email IN (:email)")  // org.springframework.data.r2dbc.repository.Query
    Flux<String> findExistingEmail(@Param("email") Collection<String> emails);
}
