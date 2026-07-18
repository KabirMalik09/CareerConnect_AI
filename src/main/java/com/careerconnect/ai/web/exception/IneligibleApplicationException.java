package com.careerconnect.ai.web.exception;

import java.util.List;

/**
 * Thrown when a student attempts to apply to a drive for which they are not eligible.
 * Maps to HTTP 400 — the request was structurally valid but failed business validation.
 *
 * Design decision: 400 (not 409) because the issue is eligibility failure, not a conflict
 * with an existing resource. The client must fix the student's profile before retrying.
 */
public class IneligibleApplicationException extends RuntimeException {

    private final List<String> reasons;

    public IneligibleApplicationException(String studentId, String driveId, List<String> reasons) {
        super(String.format("Student %s is not eligible for drive %s. Reasons: %s", studentId, driveId, reasons));
        this.reasons = reasons;
    }

    public List<String> getReasons() { return reasons; }
}
