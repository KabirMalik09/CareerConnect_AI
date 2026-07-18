package com.careerconnect.ai.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ApplyRequest {

    @NotBlank(message = "Student ID is required")
    private String studentId;
}
