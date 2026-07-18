package com.careerconnect.ai.web.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class EligibilityResponse {

    private final String studentId;
    private final String driveId;
    private final boolean eligible;
    private final List<String> reasons;
}
