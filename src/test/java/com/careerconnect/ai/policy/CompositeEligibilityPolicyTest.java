package com.careerconnect.ai.policy;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.enums.DriveStatus;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.criteria.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for CompositeEligibilityPolicy.
 * All tests are pure Java — no Spring context needed.
 * Covers: eligible student, each individual failing criterion, and multiple simultaneous failures.
 */
@DisplayName("CompositeEligibilityPolicy Tests")
class CompositeEligibilityPolicyTest {

    private CompositeEligibilityPolicy policy;
    private PlacementDrive baseDrive;

    @BeforeEach
    void setUp() {
        policy = new CompositeEligibilityPolicy(); // uses default set of all criteria

        baseDrive = PlacementDrive.builder()
                .id("DRV-001")
                .companyId("COMP-001")
                .role("Software Engineer")
                .location("Bengaluru")
                .packageLpa(15.0)
                .deadline(LocalDateTime.now().plusDays(10))
                .requiredSkills(Set.of("Java", "Spring Boot"))
                .minCgpa(7.0)
                .maxActiveBacklogs(0)
                .allowedProgrammes(Set.of("B.Tech", "M.Tech"))
                .graduationYear(2025)
                .status(DriveStatus.OPEN)
                .build();
    }

    private Student buildStudent(double cgpa, int backlogs, String programme, int gradYear, Set<String> skills) {
        return new Student("STU-001", "Alice", "alice@test.com", programme, gradYear, cgpa, backlogs, skills);
    }

    // ---- Eligible Cases ----

    @Nested
    @DisplayName("Eligible Cases")
    class EligibleCases {

        @Test
        @DisplayName("T-04: Student meeting all criteria is eligible")
        void shouldBeEligibleWhenAllCriteriaMet() {
            Student student = buildStudent(8.5, 0, "B.Tech", 2025, Set.of("Java", "Spring Boot", "SQL"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isTrue();
            assertThat(result.getReasons()).containsExactly("All eligibility criteria are met.");
        }

        @Test
        @DisplayName("Student with exactly minimum CGPA is eligible")
        void shouldBeEligibleWithExactMinCgpa() {
            Student student = buildStudent(7.0, 0, "B.Tech", 2025, Set.of("Java", "Spring Boot"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isTrue();
        }

        @Test
        @DisplayName("Drive with no criteria enforced — any student is eligible")
        void shouldBeEligibleWhenNoCriteriaEnforced() {
            PlacementDrive openDrive = PlacementDrive.builder()
                    .id("DRV-OPEN")
                    .companyId("COMP-001")
                    .role("Intern")
                    .location("Remote")
                    .packageLpa(5.0)
                    .deadline(LocalDateTime.now().plusDays(5))
                    .requiredSkills(Set.of())
                    .minCgpa(0.0)
                    .maxActiveBacklogs(-1)  // not enforced
                    .allowedProgrammes(Set.of())
                    .graduationYear(null)
                    .status(DriveStatus.OPEN)
                    .build();

            Student student = buildStudent(4.0, 5, "MBA", 2023, Set.of());

            EligibilityResult result = policy.evaluate(student, openDrive);

            assertThat(result.isEligible()).isTrue();
        }
    }

    // ---- Ineligible Cases ----

    @Nested
    @DisplayName("Ineligible Cases")
    class IneligibleCases {

        @Test
        @DisplayName("T-05: Student below minimum CGPA is ineligible")
        void shouldBeIneligibleWhenCgpaTooLow() {
            Student student = buildStudent(6.5, 0, "B.Tech", 2025, Set.of("Java", "Spring Boot"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isFalse();
            assertThat(result.getReasons()).anyMatch(r -> r.contains("CGPA"));
            assertThat(result.getReasons()).anyMatch(r -> r.contains("6.50"));
        }

        @Test
        @DisplayName("Student with too many active backlogs is ineligible")
        void shouldBeIneligibleWhenBacklogsTooHigh() {
            Student student = buildStudent(8.0, 2, "B.Tech", 2025, Set.of("Java", "Spring Boot"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isFalse();
            assertThat(result.getReasons()).anyMatch(r -> r.contains("backlogs"));
        }

        @Test
        @DisplayName("Student with wrong programme is ineligible")
        void shouldBeIneligibleWhenProgrammeNotAllowed() {
            Student student = buildStudent(8.0, 0, "BCA", 2025, Set.of("Java", "Spring Boot"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isFalse();
            assertThat(result.getReasons()).anyMatch(r -> r.contains("BCA"));
        }

        @Test
        @DisplayName("Student with wrong graduation year is ineligible")
        void shouldBeIneligibleWhenGraduationYearMismatch() {
            Student student = buildStudent(8.0, 0, "B.Tech", 2024, Set.of("Java", "Spring Boot"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isFalse();
            assertThat(result.getReasons()).anyMatch(r -> r.contains("2024"));
        }

        @Test
        @DisplayName("Student missing required skills is ineligible")
        void shouldBeIneligibleWhenSkillsMissing() {
            Student student = buildStudent(8.0, 0, "B.Tech", 2025, Set.of("Python"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isFalse();
            assertThat(result.getReasons()).anyMatch(r -> r.contains("Missing required skills"));
            assertThat(result.getReasons()).anyMatch(r -> r.toLowerCase().contains("java")
                    || r.toLowerCase().contains("spring boot"));
        }

        @Test
        @DisplayName("Multiple failing criteria — all reasons are aggregated")
        void shouldAggregateAllFailingReasons() {
            // Fails CGPA, backlogs, programme, graduation year, and skills
            Student student = buildStudent(5.0, 3, "BBA", 2022, Set.of("Photoshop"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isFalse();
            assertThat(result.getReasons()).hasSizeGreaterThanOrEqualTo(4);
        }

        @Test
        @DisplayName("Skill matching is case-insensitive")
        void shouldMatchSkillsCaseInsensitively() {
            Student student = buildStudent(8.0, 0, "B.Tech", 2025, Set.of("JAVA", "spring boot"));

            EligibilityResult result = policy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isTrue();
        }
    }

    // ---- Custom Criteria Injection ----

    @Nested
    @DisplayName("Custom Criteria Injection")
    class CustomCriteriaInjection {

        @Test
        @DisplayName("Policy with only CgpaCriterion only checks CGPA")
        void shouldOnlyCheckCgpaWhenOnlyCgpaCriterionUsed() {
            CompositeEligibilityPolicy cgpaOnlyPolicy =
                    new CompositeEligibilityPolicy(List.of(new CgpaCriterion()));

            // Fails CGPA but has wrong programme — only CGPA reason should appear
            Student student = buildStudent(5.0, 3, "BBA", 2020, Set.of());

            EligibilityResult result = cgpaOnlyPolicy.evaluate(student, baseDrive);

            assertThat(result.isEligible()).isFalse();
            assertThat(result.getReasons()).hasSize(1);
            assertThat(result.getReasons().get(0)).contains("CGPA");
        }
    }
}
