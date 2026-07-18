package com.careerconnect.ai.service;

import com.careerconnect.ai.domain.entity.Application;
import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.enums.ApplicationStatus;
import com.careerconnect.ai.domain.enums.DriveStatus;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;
import com.careerconnect.ai.repository.ApplicationRepository;
import com.careerconnect.ai.repository.DriveRepository;
import com.careerconnect.ai.repository.StudentRepository;
import com.careerconnect.ai.web.exception.DuplicateResourceException;
import com.careerconnect.ai.web.exception.IneligibleApplicationException;
import com.careerconnect.ai.web.exception.InvalidStatusTransitionException;
import com.careerconnect.ai.web.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ApplicationService.
 * Mocks all dependencies — pure business logic verification.
 */
@DisplayName("ApplicationService Tests")
@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private DriveRepository driveRepository;
    @Mock
    private EligibilityPolicy eligibilityPolicy;

    @InjectMocks
    private ApplicationService applicationService;

    private Student student;
    private PlacementDrive drive;

    @BeforeEach
    void setUp() {
        student = new Student("STU-001", "Alice", "alice@test.com", "B.Tech", 2025, 8.0, 0,
                Set.of("Java", "Spring Boot"));

        drive = PlacementDrive.builder()
                .id("DRV-001")
                .companyId("COMP-001")
                .role("SWE")
                .location("Bengaluru")
                .packageLpa(15.0)
                .deadline(LocalDateTime.now().plusDays(10))
                .requiredSkills(Set.of("Java"))
                .minCgpa(7.0)
                .maxActiveBacklogs(0)
                .allowedProgrammes(Set.of("B.Tech"))
                .graduationYear(2025)
                .status(DriveStatus.OPEN)
                .build();
    }

    // ---- apply() Tests ----

    @Nested
    @DisplayName("apply()")
    class ApplyTests {

        @Test
        @DisplayName("T-06: Eligible student can apply successfully")
        void shouldCreateApplicationForEligibleStudent() {
            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("DRV-001")).thenReturn(Optional.of(drive));
            when(eligibilityPolicy.evaluate(student, drive)).thenReturn(EligibilityResult.eligible());
            when(applicationRepository.findByStudentIdAndDriveId("STU-001", "DRV-001")).thenReturn(Optional.empty());
            when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

            Application result = applicationService.apply("STU-001", "DRV-001");

            assertThat(result).isNotNull();
            assertThat(result.getStudentId()).isEqualTo("STU-001");
            assertThat(result.getDriveId()).isEqualTo("DRV-001");
            assertThat(result.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
            verify(applicationRepository).save(any(Application.class));
        }

        @Test
        @DisplayName("T-07: Duplicate application returns DuplicateResourceException")
        void shouldRejectDuplicateApplication() {
            Application existing = new Application("APP-001", "STU-001", "DRV-001");
            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("DRV-001")).thenReturn(Optional.of(drive));
            when(eligibilityPolicy.evaluate(student, drive)).thenReturn(EligibilityResult.eligible());
            when(applicationRepository.findByStudentIdAndDriveId("STU-001", "DRV-001"))
                    .thenReturn(Optional.of(existing));

            assertThatThrownBy(() -> applicationService.apply("STU-001", "DRV-001"))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("STU-001")
                    .hasMessageContaining("DRV-001");

            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("T-08: Ineligible student application is rejected")
        void shouldRejectIneligibleApplication() {
            EligibilityResult ineligible = EligibilityResult.ineligible(
                    List.of("CGPA 5.00 is below the minimum required CGPA of 7.00."));
            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("DRV-001")).thenReturn(Optional.of(drive));
            when(eligibilityPolicy.evaluate(student, drive)).thenReturn(ineligible);

            assertThatThrownBy(() -> applicationService.apply("STU-001", "DRV-001"))
                    .isInstanceOf(IneligibleApplicationException.class);

            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("T-09: Application after deadline is rejected")
        void shouldRejectApplicationAfterDeadline() {
            PlacementDrive expiredDrive = PlacementDrive.builder()
                    .id("DRV-EXPIRED")
                    .companyId("COMP-001")
                    .role("SWE")
                    .location("Delhi")
                    .packageLpa(10.0)
                    .deadline(LocalDateTime.now().minusDays(1)) // past deadline
                    .requiredSkills(Set.of())
                    .minCgpa(0)
                    .maxActiveBacklogs(-1)
                    .allowedProgrammes(Set.of())
                    .status(DriveStatus.CLOSED)
                    .build();

            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("DRV-EXPIRED")).thenReturn(Optional.of(expiredDrive));

            assertThatThrownBy(() -> applicationService.apply("STU-001", "DRV-EXPIRED"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("deadline");
        }

        @Test
        @DisplayName("T-12: Unknown student returns ResourceNotFoundException")
        void shouldThrowWhenStudentNotFound() {
            when(studentRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> applicationService.apply("UNKNOWN", "DRV-001"))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("T-12: Unknown drive returns ResourceNotFoundException")
        void shouldThrowWhenDriveNotFound() {
            when(studentRepository.findById("STU-001")).thenReturn(Optional.of(student));
            when(driveRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> applicationService.apply("STU-001", "UNKNOWN"))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // ---- updateStatus() Tests ----

    @Nested
    @DisplayName("updateStatus()")
    class UpdateStatusTests {

        @Test
        @DisplayName("T-10: Valid transition SUBMITTED → UNDER_REVIEW succeeds")
        void shouldAllowValidTransition() {
            Application application = new Application("APP-001", "STU-001", "DRV-001");
            assertThat(application.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);

            when(applicationRepository.findById("APP-001")).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Application updated = applicationService.updateStatus("APP-001", ApplicationStatus.UNDER_REVIEW, null);

            assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.UNDER_REVIEW);
            assertThat(updated.getStatusHistory()).hasSize(2);
        }

        @Test
        @DisplayName("SUBMITTED → SHORTLISTED → SELECTED full happy path")
        void shouldAllowFullProgressionTransitions() {
            Application application = new Application("APP-002", "STU-001", "DRV-001");
            when(applicationRepository.findById("APP-002")).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            applicationService.updateStatus("APP-002", ApplicationStatus.UNDER_REVIEW, "Reviewed");
            applicationService.updateStatus("APP-002", ApplicationStatus.SHORTLISTED, "Shortlisted");
            applicationService.updateStatus("APP-002", ApplicationStatus.SELECTED, "Selected!");

            assertThat(application.getStatus()).isEqualTo(ApplicationStatus.SELECTED);
            assertThat(application.getStatusHistory()).hasSize(4); // SUBMITTED + 3 transitions
        }

        @Test
        @DisplayName("T-11: Invalid transition SELECTED → SUBMITTED throws InvalidStatusTransitionException")
        void shouldRejectInvalidTransitionSelectedToSubmitted() {
            Application application = new Application("APP-003", "STU-001", "DRV-001");
            // Manually advance to SELECTED
            application.transitionTo(ApplicationStatus.UNDER_REVIEW, "reviewed");
            application.transitionTo(ApplicationStatus.SHORTLISTED, "shortlisted");
            application.transitionTo(ApplicationStatus.SELECTED, "selected");

            when(applicationRepository.findById("APP-003")).thenReturn(Optional.of(application));

            assertThatThrownBy(() ->
                    applicationService.updateStatus("APP-003", ApplicationStatus.SUBMITTED, null))
                    .isInstanceOf(InvalidStatusTransitionException.class)
                    .hasMessageContaining("SELECTED")
                    .hasMessageContaining("SUBMITTED");
        }

        @Test
        @DisplayName("T-11: Invalid transition REJECTED → UNDER_REVIEW throws InvalidStatusTransitionException")
        void shouldRejectTransitionFromRejected() {
            Application application = new Application("APP-004", "STU-001", "DRV-001");
            application.transitionTo(ApplicationStatus.REJECTED, "Rejected");
            when(applicationRepository.findById("APP-004")).thenReturn(Optional.of(application));

            assertThatThrownBy(() ->
                    applicationService.updateStatus("APP-004", ApplicationStatus.UNDER_REVIEW, null))
                    .isInstanceOf(InvalidStatusTransitionException.class);
        }

        @Test
        @DisplayName("SUBMITTED → WITHDRAWN is valid")
        void shouldAllowWithdrawalFromSubmitted() {
            Application application = new Application("APP-005", "STU-001", "DRV-001");
            when(applicationRepository.findById("APP-005")).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Application updated = applicationService.updateStatus("APP-005", ApplicationStatus.WITHDRAWN, "Changed mind");

            assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.WITHDRAWN);
        }

        @Test
        @DisplayName("SUBMITTED → REJECTED is valid")
        void shouldAllowRejectionFromSubmitted() {
            Application application = new Application("APP-006", "STU-001", "DRV-001");
            when(applicationRepository.findById("APP-006")).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Application updated = applicationService.updateStatus("APP-006", ApplicationStatus.REJECTED, "Not a fit");

            assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
        }
    }
}
