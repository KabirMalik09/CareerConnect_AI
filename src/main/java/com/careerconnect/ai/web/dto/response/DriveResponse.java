package com.careerconnect.ai.web.dto.response;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.enums.DriveStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Builder
public class DriveResponse {

    private final String id;
    private final String companyId;
    private final String role;
    private final String location;
    private final double packageLpa;
    private final LocalDateTime deadline;
    private final Set<String> requiredSkills;
    private final double minCgpa;
    private final int maxActiveBacklogs;
    private final Set<String> allowedProgrammes;
    private final Integer graduationYear;
    private final DriveStatus status;
    private final boolean deadlinePassed;

    public static DriveResponse from(PlacementDrive drive) {
        return DriveResponse.builder()
                .id(drive.getId())
                .companyId(drive.getCompanyId())
                .role(drive.getRole())
                .location(drive.getLocation())
                .packageLpa(drive.getPackageLpa())
                .deadline(drive.getDeadline())
                .requiredSkills(drive.getRequiredSkills())
                .minCgpa(drive.getMinCgpa())
                .maxActiveBacklogs(drive.getMaxActiveBacklogs())
                .allowedProgrammes(drive.getAllowedProgrammes())
                .graduationYear(drive.getGraduationYear())
                .status(drive.getStatus())
                .deadlinePassed(drive.isDeadlinePassed())
                .build();
    }
}
