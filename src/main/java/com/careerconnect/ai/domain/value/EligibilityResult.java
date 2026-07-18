package com.careerconnect.ai.domain.value;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable value object representing the result of eligibility evaluation.
 * Contains a boolean flag and a list of human-readable reason strings.
 */
@Getter
public final class EligibilityResult {

    private final boolean eligible;
    private final List<String> reasons;

    private EligibilityResult(boolean eligible, List<String> reasons) {
        this.eligible = eligible;
        this.reasons = Collections.unmodifiableList(new ArrayList<>(reasons));
    }

    public static EligibilityResult eligible() {
        return new EligibilityResult(true, List.of("All eligibility criteria are met."));
    }

    public static EligibilityResult ineligible(List<String> reasons) {
        return new EligibilityResult(false, reasons);
    }

    public static EligibilityResult of(boolean eligible, List<String> reasons) {
        return new EligibilityResult(eligible, reasons);
    }

    @Override
    public String toString() {
        return "EligibilityResult{eligible=" + eligible + ", reasons=" + reasons + "}";
    }
}
