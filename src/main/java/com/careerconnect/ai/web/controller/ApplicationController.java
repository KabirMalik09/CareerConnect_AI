package com.careerconnect.ai.web.controller;

import com.careerconnect.ai.domain.entity.Application;
import com.careerconnect.ai.service.ApplicationService;
import com.careerconnect.ai.web.dto.request.ApplyRequest;
import com.careerconnect.ai.web.dto.request.UpdateStatusRequest;
import com.careerconnect.ai.web.dto.response.ApplicationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for Application resources.
 *
 * Endpoints:
 *   POST   /api/drives/{driveId}/applications          — submit an application
 *   GET    /api/students/{studentId}/applications       — list a student's applications
 *   GET    /api/applications/{applicationId}            — retrieve a single application
 *   PATCH  /api/applications/{applicationId}/status    — move through the status lifecycle
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    /**
     * POST /api/drives/{driveId}/applications
     * Submit an application for the student to the specified drive.
     * Returns 201 Created on success.
     */
    @PostMapping("/api/drives/{driveId}/applications")
    public ResponseEntity<ApplicationResponse> apply(
            @PathVariable String driveId,
            @Valid @RequestBody ApplyRequest request) {
        Application application = applicationService.apply(request.getStudentId(), driveId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApplicationResponse.from(application));
    }

    /**
     * GET /api/students/{studentId}/applications
     * List all applications submitted by a specific student.
     */
    @GetMapping("/api/students/{studentId}/applications")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsByStudent(
            @PathVariable String studentId) {
        List<ApplicationResponse> responses = applicationService.getApplicationsByStudent(studentId)
                .stream()
                .map(ApplicationResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * GET /api/applications/{applicationId}
     * Retrieve a single application by its ID.
     */
    @GetMapping("/api/applications/{applicationId}")
    public ResponseEntity<ApplicationResponse> getApplication(@PathVariable String applicationId) {
        Application application = applicationService.getApplication(applicationId);
        return ResponseEntity.ok(ApplicationResponse.from(application));
    }

    /**
     * PATCH /api/applications/{applicationId}/status
     * Transition the application status. Enforces the state machine:
     *   SUBMITTED → UNDER_REVIEW → SHORTLISTED → SELECTED
     *   SUBMITTED, UNDER_REVIEW → REJECTED or WITHDRAWN
     * Invalid transitions return 409.
     */
    @PatchMapping("/api/applications/{applicationId}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable String applicationId,
            @Valid @RequestBody UpdateStatusRequest request) {
        Application application = applicationService.updateStatus(
                applicationId, request.getStatus(), request.getRemark());
        return ResponseEntity.ok(ApplicationResponse.from(application));
    }
}
