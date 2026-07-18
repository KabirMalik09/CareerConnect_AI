package com.careerconnect.ai.web.controller;

import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.service.StudentService;
import com.careerconnect.ai.web.dto.request.CreateStudentRequest;
import com.careerconnect.ai.web.dto.request.UpdateStudentRequest;
import com.careerconnect.ai.web.dto.response.StudentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for Student resources.
 * Thin layer: validates input, delegates to StudentService, maps to DTOs.
 */
@Slf4j
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    /**
     * POST /api/students
     * Create a new student profile.
     */
    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        Student student = studentService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(StudentResponse.from(student));
    }

    /**
     * GET /api/students/{studentId}
     * Retrieve a student by ID.
     */
    @GetMapping("/{studentId}")
    public ResponseEntity<StudentResponse> getStudent(@PathVariable String studentId) {
        Student student = studentService.getStudent(studentId);
        return ResponseEntity.ok(StudentResponse.from(student));
    }

    /**
     * PUT /api/students/{studentId}
     * Update a student's profile (email is immutable).
     */
    @PutMapping("/{studentId}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable String studentId,
            @Valid @RequestBody UpdateStudentRequest request) {
        Student student = studentService.updateStudent(studentId, request);
        return ResponseEntity.ok(StudentResponse.from(student));
    }

    /**
     * GET /api/students
     * List all students.
     */
    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        List<StudentResponse> responses = studentService.getAllStudents().stream()
                .map(StudentResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
}
