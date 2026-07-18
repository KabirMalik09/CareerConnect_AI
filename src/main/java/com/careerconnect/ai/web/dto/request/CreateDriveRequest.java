package com.careerconnect.ai.web.dto.request;

import com.careerconnect.ai.domain.enums.DriveStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class CreateDriveRequest {

    @NotBlank(message = "Company ID is required")
    private String companyId;

    @NotBlank(message = "Role is required")
    @Size(min = 2, max = 150, message = "Role must be between 2 and 150 characters")
    private String role;

    @NotBlank(message = "Location is required")
    private String location;

    @DecimalMin(value = "0.0", message = "Package LPA must be positive")
    private double packageLpa;

    @NotNull(message = "Deadline is required")
    @Future(message = "Deadline must be a future date/time")
    private LocalDateTime deadline;

    private Set<String> requiredSkills;

    @DecimalMin(value = "0.0", message = "Minimum CGPA must be at least 0.0")
    @DecimalMax(value = "10.0", message = "Minimum CGPA must not exceed 10.0")
    private double minCgpa;

    @Min(value = -1, message = "Max active backlogs must be -1 (not enforced) or >= 0")
    private int maxActiveBacklogs = -1;

    private Set<String> allowedProgrammes;

    private Integer graduationYear;

    private DriveStatus status = DriveStatus.OPEN;
}
