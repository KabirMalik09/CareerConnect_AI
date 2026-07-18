package com.careerconnect.ai.repository;

import com.careerconnect.ai.domain.entity.Student;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for Student persistence.
 * Services depend only on this interface — never on InMemory implementations.
 */
public interface StudentRepository {

    Student save(Student student);

    Optional<Student> findById(String id);

    Optional<Student> findByEmail(String email);

    List<Student> findAll();

    void deleteById(String id);
}
