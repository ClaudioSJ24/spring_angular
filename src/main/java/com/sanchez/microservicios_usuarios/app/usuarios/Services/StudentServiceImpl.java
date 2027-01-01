package com.sanchez.microservicios_usuarios.app.usuarios.Services;

import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.DuplicateResourceException;
import com.sanchez.microservicios_usuarios.app.usuarios.exceptions.NotFoundException;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentRequest;
import com.sanchez.microservicios_usuarios.app.usuarios.models.dto.StudentResponse;
import com.sanchez.microservicios_usuarios.app.usuarios.models.entity.Student;
import com.sanchez.microservicios_usuarios.app.usuarios.models.mapper.MapperStudent;
import com.sanchez.microservicios_usuarios.app.usuarios.repositories.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /**
     *
     * @param pageable
     * Retrieve the students for the requested page.
     * Convert each one into a StudentResponse and group them into a list.
     * Use zipWith to combine the list with the total number of records (count()).
     * Construct a PageImpl containing the data, pagination information, and the total count.
     * @return Mono<Page<StudentResponse>>
     */
    @Override
    @Transactional(readOnly = true)
    public Mono<Page<StudentResponse>> findAll(Pageable pageable) {

        return studentRepository.findAllBy(pageable)
                //Transforms a value synchronously
                .map(MapperStudent::toResponse)
                //Converts a Flux<T> into a Mono<List<T>>
                .collectList()
                //Combines two results
                .zipWith(studentRepository.count())
                //Transforms a value synchronously
                .map(t -> new PageImpl<>(t.getT1(), pageable, t.getT2()));
    }

    /**
     *
     * @param id
     * Finds the student and converts them to a DTO. If they do not exist, it returns a 404.
     * @return Mono<StudentResponse>
     */

    @Override
    @Transactional(readOnly = true)

    public Mono<StudentResponse> findById(Long id) {
        return findStudent(id)
                //Transforms a value synchronously
                .map(MapperStudent::toResponse);

    }

    /**
     *
     * @param requests
     * Convert the requests into entities.
     * Normalize the email addresses (remove spaces and convert to lowercase).
     * If any email address already exists in the database, return a 409 status code and specify which ones.
     * If everything is valid, save the list and return the created records.
     * @return Mono<List<StudentResponse>>
     */
    @Override
    @Transactional
    public Mono<List<StudentResponse>> createAll(List<StudentRequest> requests) {

        List<Student> students = requests
                .stream()
                //Transforms a value synchronously
                .map(MapperStudent::toEntity)
                .toList();

        students.forEach(s -> s.setEmail(MapperStudent.normalizeEmail(s.getEmail())));

        List<String> emails = students
                .stream()
                //Transforms a value synchronously
                .map(Student::getEmail)
                .toList();

        Set<String> seen = new HashSet<>();

        Optional<String> duplicated = emails.stream()
                .filter(email -> !seen.add(email))
                .findFirst();

        return duplicated.<Mono<List<StudentResponse>>>map(s -> Mono.error(duplicatedEmail(s))).orElseGet(() -> studentRepository
                .findExistingEmail(emails)
                //Converts a Flux<T> into a Mono<List<T>>
                .collectList()
                //Chains another reactive operation, such as a query
                .flatMap(
                        existing -> existing.isEmpty()
                                ? studentRepository.saveAll(students)
                                //Transforms a value synchronously
                                .map(MapperStudent::toResponse)
                                //Converts a Flux<T> into a Mono<List<T>>
                                .collectList()
                                : Mono.error(duplicatedEmail(String.join(", ", existing)))));

        /**
         *
         return studentRepository
         .findExistingEmail(emails)
         //Converts a Flux<T> into a Mono<List<T>>
         .collectList()
         //Chains another reactive operation, such as a query
         .flatMap(
         existing -> existing.isEmpty()
         ? studentRepository.saveAll(students)
         //Transforms a value synchronously
         .map(MapperStudent::toResponse)
         //Converts a Flux<T> into a Mono<List<T>>
         .collectList()
         :Mono.error(duplicatedEmail(String.join(", ", existing))));
         */

    }

    /**
     *
     * @param id
     * @param request
     * Find the student (404 if they do not exist).
     * Check that no other student is using the email address (409 if it is in use).
     * Update the first name, last name, and email address, and save.
     * @return Mono<StudentResponse>
     */
    @Override
    @Transactional
    public Mono<StudentResponse> update(Long id, StudentRequest request) {

        String email = MapperStudent.normalizeEmail(request.email());

        return findStudent(id)
                //Chains another reactive operation, such as a query
                .flatMap( s -> studentRepository.existsByEmailAndIdNot(email, id)
                        //Chains another reactive operation, such as a query
                        .flatMap(
                                exists -> {
                                    if (exists){
                                        return Mono.error(duplicatedEmail(email));
                                    }
                                    s.setName(request.name());
                                    s.setLastName(request.lastName());
                                    s.setEmail(email);
                                    return studentRepository.save(s);
                                }
                        ))
                //Transforms a value synchronously
                .map(MapperStudent::toResponse);

    }

    /**
     *
     * @param id
     * It verifies that it exists (returning 404 if it does not) and deletes it. The deletion is physical.
     * @return Mono<Void>
     */
    @Override
    @Transactional
    public Mono<Void> deleteById(Long id) {
        return findStudent(id)
                //Chains another reactive operation, such as a query
                .flatMap(studentRepository::delete);
    }

    private Mono<Student> findStudent(Long id) {
        return studentRepository.findById(id)
                .switchIfEmpty(Mono.error(
                        notFoundId(id)));
    }

    private NotFoundException notFoundId(Long id) {
        return new NotFoundException("Student with " + id + " no found");
    }

    private DuplicateResourceException duplicatedEmail(String email) {
        return new DuplicateResourceException("A student with that email already exists " + email);
    }
}
