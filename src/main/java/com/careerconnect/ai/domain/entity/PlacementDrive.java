package com.careerconnect.ai.domain.entity;

import com.careerconnect.ai.domain.enums.DriveStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * PlacementDrive entity. Uses Builder pattern due to many optional eligibility criteria fields.
 * State changes (e.g., closing a drive) go through explicit methods.
 */
@Getter
@Builder
public class PlacementDrive {

    private final String id;
    private final String companyId;
    private final String role;
    private final String location;
    private final double packageLpa;
    private final LocalDateTime deadline;
    private final Set<String> requiredSkills;

    // Eligibility criteria — all optional (null/0 means "not enforced")
    private final double minCgpa;
    private final int maxActiveBacklogs;
    private final Set<String> allowedProgrammes;
    private final Integer graduationYear;

    private DriveStatus status;

    public Set<String> getRequiredSkills() {
        return requiredSkills != null ? Collections.unmodifiableSet(requiredSkills) : Collections.emptySet();
    }

    public Set<String> getAllowedProgrammes() {
        return allowedProgrammes != null ? Collections.unmodifiableSet(allowedProgrammes) : Collections.emptySet();
    }

    /**
     * Closes this drive. Can only close an OPEN drive.
     */
    public void close() {
        if (this.status == DriveStatus.OPEN) {
            this.status = DriveStatus.CLOSED;
        }
    }

    public boolean isDeadlinePassed() {
        return LocalDateTime.now().isAfter(deadline);
    }

    @Override
    public String toString() {
        return "PlacementDrive{id='" + id + "', role='" + role + "', companyId='" + companyId + "', status=" + status + "}";
    }
}
