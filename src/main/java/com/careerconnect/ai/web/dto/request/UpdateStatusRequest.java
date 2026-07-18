package com.careerconnect.ai.web.dto.request;

import com.careerconnect.ai.domain.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateStatusRequest {

    @NotNull(message = "New status is required")
    private ApplicationStatus status;

    private String remark;
}
