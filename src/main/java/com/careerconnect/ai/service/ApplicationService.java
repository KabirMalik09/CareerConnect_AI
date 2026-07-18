package com.careerconnect.ai.service;

import com.careerconnect.ai.domain.entity.Application;
import com.careerconnect.ai.domain.enums.ApplicationStatus;
import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;
import com.careerconnect.ai.repository.ApplicationRepository;
import com.careerconnect.ai.repository.DriveRepository;
import com.careerconnect.ai.repository.StudentRepository;
import com.careerconnect.ai.util.IdGenerator;
import com.careerconnect.ai.web.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ApplicationService orchestrates the full application lifecycle.
 *
 * State machine transitions (enforced in validateTransition):
 *   SUBMITTED  → UNDER_REVIEW
 *   UNDER_REVIEW → SHORTLISTED
 *   SHORTLISTED → SELECTED
 *   SUBMITTED, UNDER_REVIEW → REJECTED
 *   SUBMITTED, UNDER_REVIEW → WITHDRAWN
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final DriveRepository driveRepository;
    private final EligibilityPolicy eligibilityPolicy;

    // Allowed state machine transitions: from → set of valid "to" states
    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED_TRANSITIONS = Map.of(
            ApplicationStatus.SUBMITTED,    EnumSet.of(ApplicationStatus.UNDER_REVIEW, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN),
            ApplicationStatus.UNDER_REVIEW, EnumSet.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN),
            ApplicationStatus.SHORTLISTED,  EnumSet.of(ApplicationStatus.SELECTED),
            ApplicationStatus.SELECTED,     EnumSet.noneOf(ApplicationStatus.class),
            ApplicationStatus.REJECTED,     EnumSet.noneOf(ApplicationStatus.class),
            ApplicationStatus.WITHDRAWN,    EnumSet.noneOf(ApplicationStatus.class)
    );

    /**
     * Submits an application for a student to a drive.
     *
     * Rules:
     * 1. Student and Drive must exist.
     * 2. Drive deadline must not have passed.
     * 3. Student must be eligible per the policy.
     * 4. No existing application for this student+drive combination.
     */
    public Application apply(String studentId, String driveId) {
        log.info("Application attempt: studentId={}, driveId={}", studentId, driveId);

        // 1. Load entities (404 if missing)
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", driveId));

        // 2. Deadline check
        if (drive.isDeadlinePassed()) {
            throw new IllegalArgumentException(
                    "The deadline for drive '" + driveId + "' has passed on " + drive.getDeadline() + ".");
        }

        // 3. Eligibility check
        EligibilityResult eligibility = eligibilityPolicy.evaluate(student, drive);
        if (!eligibility.isEligible()) {
            log.warn("Ineligible application: studentId={}, driveId={}, reasons={}", studentId, driveId, eligibility.getReasons());
            throw new IneligibleApplicationException(studentId, driveId, eligibility.getReasons());
        }

        // 4. Duplicate check
        applicationRepository.findByStudentIdAndDriveId(studentId, driveId).ifPresent(existing -> {
            throw new DuplicateResourceException("DUPLICATE_APPLICATION",
                    "Student " + studentId + " has already applied to drive " + driveId + ".");
        });

        // 5. Create application
        String applicationId = IdGenerator.generateId("APP");
        Application application = new Application(applicationId, studentId, driveId);
        Application saved = applicationRepository.save(application);
        log.info("Application created: id={}", saved.getId());
        return saved;
    }

    /**
     * Updates the status of an application, enforcing the state machine.
     */
    public Application updateStatus(String applicationId, ApplicationStatus newStatus, String remark) {
        log.info("Status update: applicationId={}, newStatus={}", applicationId, newStatus);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));

        validateTransition(application.getStatus(), newStatus);

        String effectiveRemark = (remark != null && !remark.isBlank()) ? remark
                : "Status changed to " + newStatus + ".";
        application.transitionTo(newStatus, effectiveRemark);
        applicationRepository.save(application);

        log.info("Application {} transitioned: {} → {}", applicationId, application.getStatus(), newStatus);
        return application;
    }

    public Application getApplication(String applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));
    }

    public List<Application> getApplicationsByStudent(String studentId) {
        // Verify student exists
        studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        return applicationRepository.findByStudentId(studentId);
    }

    private void validateTransition(ApplicationStatus current, ApplicationStatus next) {
        Set<ApplicationStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(next)) {
            throw new InvalidStatusTransitionException(current, next);
        }
    }
}
