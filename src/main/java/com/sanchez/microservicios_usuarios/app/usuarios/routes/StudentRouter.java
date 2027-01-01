package com.sanchez.microservicios_usuarios.app.usuarios.routes;

import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.DuplicateResourceException;
import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.NotFoundException;
import com.sanchez.microservicios_usuarios.app.usuarios.handlers.StudentHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.Objects;

/**
 * The request passes through these layers:
 *
 * HTTP → StudentRouter → StudentHandler → StudentService → StudentRepository → MySQL
 *
 * @Configuration indicates that the class defines beans.
 * The @Bean studentRoutes returns a RouterFunction, which WebFlux consults for each request.
 */
@Configuration
public class StudentRouter {

    @Bean
    public RouterFunction<ServerResponse> studentRoutes(StudentHandler handler) {
        return RouterFunctions.route()
                .GET("/", handler::getAll)          //200 with a page
                .GET("/{id}", handler::getById)     //200 with a student
                .POST("/", handler::create)         //201 with the created list
                .PUT("/{id}", handler::update)      //200 with the updated item
                .DELETE("/{id}", handler::delete)   //204 with no body
                .filter(this::handleErrors)
                .build();
    }

    private Mono<ServerResponse> handleErrors(ServerRequest request,
                                              HandlerFunction<ServerResponse> next) {
        return Mono.defer(() -> next.handle(request))
                .onErrorResume(NotFoundException.class,
                        e -> error(HttpStatus.NOT_FOUND, e.getMessage()))
                .onErrorResume(DuplicateResourceException.class,
                        e -> error(HttpStatus.CONFLICT, e.getMessage()))
                .onErrorResume(ResponseStatusException.class,
                        e -> error(e.getStatusCode(), Objects.toString(e.getReason(), "")));
    }

    private Mono<ServerResponse> error(HttpStatusCode status, String message) {
        return ServerResponse.status(status).bodyValue(Map.of("message", message));
    }
}
