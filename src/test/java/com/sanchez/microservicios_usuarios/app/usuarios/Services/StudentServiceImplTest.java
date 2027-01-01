package com.sanchez.microservicios_usuarios.app.usuarios.Services;

import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.DuplicateResourceException;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import com.sanchez.microservicios_usuarios.app.usuarios.repositories.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentServiceImpl service;

    private Student student(Long id, String email) {
        Student s = new Student("Ana", "López", email);
        s.setId(id);
        return s;
    }

    private StudentRequest request(String email) {
        return new StudentRequest("Ana", "López", email);
    }

    @Test
    void findAll_returns_page_with_total() {
        Pageable pageable = PageRequest.of(0, 2);
        when(repository.findAllBy(pageable))
                .thenReturn(Flux.just(student(1L, "a@mail.com"), student(2L, "b@mail.com")));
        when(repository.count()).thenReturn(Mono.just(5L));

        StepVerifier.create(service.findAll(pageable))
                .assertNext(page -> {
                    assertThat(page.getContent()).hasSize(2);
                    assertThat(page.getTotalElements()).isEqualTo(5);
                    assertThat(page.getTotalPages()).isEqualTo(3);
                })
                .verifyComplete();
    }

    @Test
    void findById_returns_student() {
        when(repository.findById(1L)).thenReturn(Mono.just(student(1L, "a@mail.com")));

        StepVerifier.create(service.findById(1L))
                .assertNext(r -> assertThat(r.email()).isEqualTo("a@mail.com"))
                .verifyComplete();
    }

    @Test
    void findById_completes_empty_when_not_found() {
        when(repository.findById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(service.findById(1L))
                .verifyComplete();
    }

    @Test
    void createAll_normalizes_emails_and_saves() {
        when(repository.findExistingEmail(List.of("ana@mail.com"))).thenReturn(Flux.empty());
        when(repository.saveAll(anyList()))
                .thenAnswer(inv -> Flux.fromIterable(inv.<List<Student>>getArgument(0)));

        StepVerifier.create(service.createAll(List.of(request("  ANA@mail.com "))))
                .assertNext(list -> assertThat(list)
                        .extracting(StudentResponse::email)
                        .containsExactly("ana@mail.com"))
                .verifyComplete();
    }

    @Test
    void createAll_fails_when_request_has_duplicates() {
        var requests = List.of(request("ana@mail.com"), request("ANA@mail.com"));

        StepVerifier.create(service.createAll(requests))
                .expectError(DuplicateResourceException.class)
                .verify();

        verifyNoInteractions(repository);
    }

    @Test
    void createAll_fails_when_email_already_exists() {
        when(repository.findExistingEmail(List.of("ana@mail.com")))
                .thenReturn(Flux.just("ana@mail.com"));

        StepVerifier.create(service.createAll(List.of(request("ana@mail.com"))))
                .expectError(DuplicateResourceException.class)
                .verify();

        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void update_saves_with_normalized_email() {
        Student existing = student(1L, "old@mail.com");
        when(repository.findById(1L)).thenReturn(Mono.just(existing));
        when(repository.existsByEmailAndIdNot("ana@mail.com", 1L)).thenReturn(Mono.just(false));
        when(repository.save(existing)).thenReturn(Mono.just(existing));

        StepVerifier.create(service.update(1L, request(" ANA@mail.com ")))
                .assertNext(r -> assertThat(r.email()).isEqualTo("ana@mail.com"))
                .verifyComplete();
    }

    @Test
    void update_fails_when_email_belongs_to_another_student() {
        when(repository.findById(1L)).thenReturn(Mono.just(student(1L, "old@mail.com")));
        when(repository.existsByEmailAndIdNot("ana@mail.com", 1L)).thenReturn(Mono.just(true));

        StepVerifier.create(service.update(1L, request("ana@mail.com")))
                .expectError(DuplicateResourceException.class)
                .verify();

        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void update_returns_404_when_not_found() {
        when(repository.findById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(service.update(1L, request("ana@mail.com")))
                .expectErrorSatisfies(this::assertNotFound)
                .verify();
    }

    @Test
    void deleteById_deletes_student() {
        Student existing = student(1L, "a@mail.com");
        when(repository.findById(1L)).thenReturn(Mono.just(existing));
        when(repository.delete(existing)).thenReturn(Mono.empty());

        StepVerifier.create(service.deleteById(1L))
                .verifyComplete();

        verify(repository).delete(existing);
    }

    @Test
    void deleteById_returns_404_when_not_found() {
        when(repository.findById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(service.deleteById(1L))
                .expectErrorSatisfies(this::assertNotFound)
                .verify();

        verify(repository, never()).delete(any(Student.class));
    }

    private void assertNotFound(Throwable error) {
        assertThat(error).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }
}