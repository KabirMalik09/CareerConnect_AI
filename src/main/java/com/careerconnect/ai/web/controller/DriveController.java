package com.careerconnect.ai.web.controller;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.enums.DriveStatus;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.service.DriveService;
import com.careerconnect.ai.service.EligibilityService;
import com.careerconnect.ai.web.dto.request.CreateDriveRequest;
import com.careerconnect.ai.web.dto.response.DriveResponse;
import com.careerconnect.ai.web.dto.response.EligibilityResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for PlacementDrive resources and eligibility evaluation.
 */
@Slf4j
@RestController
@RequestMapping("/api/drives")
@RequiredArgsConstructor
public class DriveController {

    private final DriveService driveService;
    private final EligibilityService eligibilityService;

    /**
     * POST /api/drives
     * Create a new placement drive for a company.
     */
    @PostMapping
    public ResponseEntity<DriveResponse> createDrive(@Valid @RequestBody CreateDriveRequest request) {
        PlacementDrive drive = driveService.createDrive(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(DriveResponse.from(drive));
    }

    /**
     * GET /api/drives
     * List all drives, with optional filters: companyId, role (partial), status, location (partial).
     */
    @GetMapping
    public ResponseEntity<List<DriveResponse>> listDrives(
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) DriveStatus status,
            @RequestParam(required = false) String location) {
        List<DriveResponse> responses = driveService.listDrives(companyId, role, status, location)
                .stream()
                .map(DriveResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * GET /api/drives/{driveId}
     * Retrieve a specific placement drive by ID.
     */
    @GetMapping("/{driveId}")
    public ResponseEntity<DriveResponse> getDrive(@PathVariable String driveId) {
        PlacementDrive drive = driveService.getDrive(driveId);
        return ResponseEntity.ok(DriveResponse.from(drive));
    }

    /**
     * GET /api/drives/{driveId}/eligibility/{studentId}
     * Evaluate and return a student's eligibility for a drive with human-readable reasons.
     * The result is deterministic — the LLM does NOT participate here.
     */
    @GetMapping("/{driveId}/eligibility/{studentId}")
    public ResponseEntity<EligibilityResponse> checkEligibility(
            @PathVariable String driveId,
            @PathVariable String studentId) {
        EligibilityResult result = eligibilityService.evaluate(studentId, driveId);
        EligibilityResponse response = EligibilityResponse.builder()
                .studentId(studentId)
                .driveId(driveId)
                .eligible(result.isEligible())
                .reasons(result.getReasons())
                .build();
        return ResponseEntity.ok(response);
    }
}
