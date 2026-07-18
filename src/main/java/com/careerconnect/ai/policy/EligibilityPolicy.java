package com.careerconnect.ai.policy;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;

/**
 * Strategy interface for eligibility evaluation.
 * Implementations can be swapped per drive type or business rule set.
 */
public interface EligibilityPolicy {

    /**
     * Evaluates whether a student meets the eligibility criteria of a placement drive.
     *
     * @param student the candidate student
     * @param drive   the target placement drive
     * @return an {@link EligibilityResult} indicating eligibility and reasons
     */
    EligibilityResult evaluate(Student student, PlacementDrive drive);
}
