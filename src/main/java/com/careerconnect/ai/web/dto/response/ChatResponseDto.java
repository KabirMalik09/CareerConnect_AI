package com.careerconnect.ai.web.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatResponseDto {

    private final String answer;
    private final String model;
    private final boolean advisory;
}
