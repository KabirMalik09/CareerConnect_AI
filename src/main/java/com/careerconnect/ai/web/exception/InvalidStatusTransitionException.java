package com.careerconnect.ai.web.exception;

import com.careerconnect.ai.domain.enums.ApplicationStatus;

/**
 * Thrown when an application status transition is not allowed by the state machine.
 * Maps to HTTP 409.
 */
public class InvalidStatusTransitionException extends RuntimeException {

    private final ApplicationStatus from;
    private final ApplicationStatus to;

    public InvalidStatusTransitionException(ApplicationStatus from, ApplicationStatus to) {
        super(String.format("Invalid status transition from %s to %s.", from, to));
        this.from = from;
        this.to = to;
    }

    public ApplicationStatus getFrom() { return from; }
    public ApplicationStatus getTo() { return to; }
}
