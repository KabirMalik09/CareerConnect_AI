package com.careerconnect.ai.domain.enums;

/**
 * Lifecycle states for a student's application.
 *
 * Allowed transitions (enforced by ApplicationService):
 *   SUBMITTED  → UNDER_REVIEW → SHORTLISTED → SELECTED
 *   SUBMITTED, UNDER_REVIEW   → REJECTED
 *   SUBMITTED, UNDER_REVIEW   → WITHDRAWN
 */
public enum ApplicationStatus {
    SUBMITTED,
    UNDER_REVIEW,
    SHORTLISTED,
    SELECTED,
    REJECTED,
    WITHDRAWN
}
