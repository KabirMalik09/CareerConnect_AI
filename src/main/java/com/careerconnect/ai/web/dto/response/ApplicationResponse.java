package com.careerconnect.ai.web.dto.response;

import com.careerconnect.ai.domain.entity.Application;
import com.careerconnect.ai.domain.enums.ApplicationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class ApplicationResponse {

    private final String id;
    private final String studentId;
    private final String driveId;
    private final ApplicationStatus status;
    private final LocalDateTime submittedAt;
    private final List<StatusHistoryItem> statusHistory;

    @Getter
    @Builder
    public static class StatusHistoryItem {
        private final ApplicationStatus status;
        private final LocalDateTime timestamp;
        private final String remark;
    }

    public static ApplicationResponse from(Application application) {
        List<StatusHistoryItem> history = application.getStatusHistory().stream()
                .map(entry -> StatusHistoryItem.builder()
                        .status(entry.status())
                        .timestamp(entry.timestamp())
                        .remark(entry.remark())
                        .build())
                .collect(Collectors.toList());

        return ApplicationResponse.builder()
                .id(application.getId())
                .studentId(application.getStudentId())
                .driveId(application.getDriveId())
                .status(application.getStatus())
                .submittedAt(application.getSubmittedAt())
                .statusHistory(history)
                .build();
    }
}
