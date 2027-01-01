package com.sanchez.microservicios_usuarios.app.usuarios.handlers;

import com.sanchez.microservicios_usuarios.app.usuarios.Services.StudentService;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import jakarta.validation.Validator;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

/**
 * The request passes through these layers:
 *
 * HTTP → StudentRouter → StudentHandler → StudentService → StudentRepository → MySQL
 */

@Component
public class StudentHandler {

    private static final Set<String> SORT_FIELDS =
            Set.of("id", "name", "lastName", "email", "createdAt", "updatedAt");

    private final StudentService studentService;
    private final Validator validator;

    public StudentHandler(StudentService studentService, Validator validator) {
        this.studentService = studentService;
        this.validator = validator;
    }

    /**
     * Construct the Pageable, request the page, and write it using bodyValue.
     * @param request ServerRequest
     * @return Mono<ServerResponse>
     */
    public Mono<ServerResponse> getAll(ServerRequest request) {
        return studentService.findAll(pageable(request))
                .flatMap(page -> ServerResponse.ok().bodyValue(page));
    }

    /**
     * Read the route ID and perform a lookup. The 404 error originates from the service.
     * @param request ServerRequest
     * @return Mono<ServerResponse>
     */
    public Mono<ServerResponse> getById(ServerRequest request) {
        return studentService.findById(id(request))
                .flatMap(student -> ServerResponse.ok().bodyValue(student));
    }

    /**
     * `bodyToMono` reads the JSON as a `List<StudentRequest>`.
     * `ParameterizedTypeReference` preserves the generic type, which Java otherwise erases at runtime.
     * `switchIfEmpty` rejects an empty body.
     * It verifies that there are between 1 and 10 elements and validates each one.
     * `flatMap` calls the service and constructs the 201 response.
     * @param request ServerRequest
     * @return Mono<ServerResponse>
     */
    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(new ParameterizedTypeReference<List<StudentRequest>>() {})
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException("Body is required")))
                .flatMap(students -> {
                    if (students.isEmpty() || students.size() > 10) {
                        return Mono.error(new ServerWebInputException(
                                "The list must have between 1 and 10 students"));
                    }
                    students.forEach(this::validate);
                    return studentService.createAll(students);
                })
                .flatMap(created -> ServerResponse.status(HttpStatus.CREATED).bodyValue(created));
    }

    /**
     * Read the ID and the body,
     * validate using `doOnNext`, and perform an update.
     * If the validation throws an exception, the service is not called.
     * @param request ServerRequest
     * @return Mono<ServerResponse>
     */
    public Mono<ServerResponse> update(ServerRequest request) {
        Long id = id(request);

        return request.bodyToMono(StudentRequest.class)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException("Body is required")))
                .doOnNext(this::validate)
                .flatMap(body -> studentService.update(id, body))
                .flatMap(updated -> ServerResponse.ok().bodyValue(updated));
    }

    /**
     *Use `then` because `Mono<Void>` does not emit any value
     * @param request ServerRequest
     * @return Mono<ServerResponse>
     */
    public Mono<ServerResponse> delete(ServerRequest request) {
        return studentService.deleteById(id(request))
                .then(ServerResponse.noContent().build());
    }

    /**
     *It processes the annotations in StudentRequest (@NotBlank, @Email, @Size) and reports the first violation encountered,
     * with no guaranteed order.
     * @param student StudentRequest
     */
    private void validate(StudentRequest student) {
        if (student == null) {
            throw new ServerWebInputException("Student must not be null");
        }
        var violations = validator.validate(student);
        if (!violations.isEmpty()) {
            var violation = violations.iterator().next();
            throw new ServerWebInputException(
                    violation.getPropertyPath() + ": " + violation.getMessage());
        }
    }

    /**
     *id: Convert the path text to Long. /abc produces 400.
     * @param request ServerRequest
     * @return Long
     */
    private Long id(ServerRequest request) {
        try {
            return Long.valueOf(request.pathVariable("id"));
        } catch (NumberFormatException e) {
            throw new ServerWebInputException("Invalid id");
        }
    }

    /**
     * Reads `page`, `size`, and `sort`, with default values ​​of 0, 4, and `id`, respectively.
     * Limits `size` to 100, and ensures that `SORT_FIELDS` only allows sorting by recognized fields.
     * @param request ServerRequest
     * @return Pageable
     */
    // Ejemplo: ?page=0&size=4&sort=name,desc
    private Pageable pageable(ServerRequest request) {
        try {
            int page = Integer.parseInt(request.queryParam("page").orElse("0"));
            int size = Integer.parseInt(request.queryParam("size").orElse("4"));
            String[] sort = request.queryParam("sort").orElse("id").split(",");

            if (!SORT_FIELDS.contains(sort[0])) {
                throw new ServerWebInputException("Invalid sort field");
            }
            var direction = sort.length > 1
                    ? Sort.Direction.fromString(sort[1])
                    : Sort.Direction.ASC;

            return PageRequest.of(page, Math.min(size, 100), Sort.by(direction, sort[0]));
        } catch (IllegalArgumentException e) {
            throw new ServerWebInputException("Invalid pagination parameters");
        }
    }
}
