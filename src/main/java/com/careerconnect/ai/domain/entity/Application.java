package com.careerconnect.ai.domain.entity;

import com.careerconnect.ai.domain.enums.ApplicationStatus;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Application entity representing a student's application to a placement drive.
 * Tracks full status history with timestamps.
 */
@Getter
public class Application {

    private final String id;
    private final String studentId;
    private final String driveId;
    private final LocalDateTime submittedAt;
    private ApplicationStatus status;
    private final List<StatusHistoryEntry> statusHistory;

    public Application(String id, String studentId, String driveId) {
        this.id = id;
        this.studentId = studentId;
        this.driveId = driveId;
        this.submittedAt = LocalDateTime.now();
        this.status = ApplicationStatus.SUBMITTED;
        this.statusHistory = new ArrayList<>();
        this.statusHistory.add(new StatusHistoryEntry(ApplicationStatus.SUBMITTED, this.submittedAt, "Application submitted."));
    }

    /**
     * Transitions the application to a new status.
     * Callers (ApplicationService) are responsible for validating the transition
     * before calling this method.
     */
    public void transitionTo(ApplicationStatus newStatus, String remark) {
        this.status = newStatus;
        this.statusHistory.add(new StatusHistoryEntry(newStatus, LocalDateTime.now(), remark));
    }

    public List<StatusHistoryEntry> getStatusHistory() {
        return Collections.unmodifiableList(statusHistory);
    }

    /**
     * Inner record representing a single status history entry.
     */
    public record StatusHistoryEntry(ApplicationStatus status, LocalDateTime timestamp, String remark) {}

    @Override
    public String toString() {
        return "Application{id='" + id + "', studentId='" + studentId + "', driveId='" + driveId + "', status=" + status + "}";
    }
}
