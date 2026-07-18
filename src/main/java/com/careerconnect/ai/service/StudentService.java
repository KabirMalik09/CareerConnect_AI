package com.careerconnect.ai.service;

import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.repository.StudentRepository;
import com.careerconnect.ai.util.IdGenerator;
import com.careerconnect.ai.web.dto.request.CreateStudentRequest;
import com.careerconnect.ai.web.dto.request.UpdateStudentRequest;
import com.careerconnect.ai.web.exception.DuplicateResourceException;
import com.careerconnect.ai.web.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    public Student createStudent(CreateStudentRequest request) {
        log.info("Creating student with email={}", request.getEmail());

        // Business validation: unique email
        studentRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
            throw new DuplicateResourceException("DUPLICATE_STUDENT_EMAIL",
                    "A student with email '" + request.getEmail() + "' already exists.");
        });

        String id = IdGenerator.generateId("STU");
        Student student = new Student(
                id,
                request.getName(),
                request.getEmail(),
                request.getProgramme(),
                request.getGraduationYear(),
                request.getCgpa(),
                request.getActiveBacklogs(),
                request.getSkills()
        );
        Student saved = studentRepository.save(student);
        log.info("Student created successfully: id={}", saved.getId());
        return saved;
    }

    public Student getStudent(String studentId) {
        log.info("Fetching student id={}", studentId);
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
    }

    public Student updateStudent(String studentId, UpdateStudentRequest request) {
        log.info("Updating student id={}", studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        student.updateProfile(
                request.getName(),
                request.getProgramme(),
                request.getGraduationYear(),
                request.getCgpa(),
                request.getActiveBacklogs(),
                request.getSkills()
        );
        Student updated = studentRepository.save(student);
        log.info("Student updated: id={}", studentId);
        return updated;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
}
