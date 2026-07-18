package com.careerconnect.ai.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ChatRequestDto {

    @NotBlank(message = "studentId is required")
    private String studentId;

    @NotBlank(message = "driveId is required")
    private String driveId;

    @NotBlank(message = "message is required")
    @Size(max = 2000, message = "Message must not exceed 2000 characters")
    private String message;
}
