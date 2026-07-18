package com.careerconnect.ai.policy.criteria;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks that the student's programme is in the drive's allowed programmes list.
 * If the allowed programmes set is empty, the criterion is not enforced.
 */
public class ProgrammeCriterion implements EligibilityPolicy {

    @Override
    public EligibilityResult evaluate(Student student, PlacementDrive drive) {
        List<String> reasons = new ArrayList<>();
        if (drive.getAllowedProgrammes() != null && !drive.getAllowedProgrammes().isEmpty()) {
            boolean match = drive.getAllowedProgrammes().stream()
                    .anyMatch(p -> p.equalsIgnoreCase(student.getProgramme()));
            if (!match) {
                reasons.add(String.format(
                        "Programme '%s' is not in the list of allowed programmes: %s.",
                        student.getProgramme(), drive.getAllowedProgrammes()
                ));
            }
        }
        return EligibilityResult.of(reasons.isEmpty(), reasons);
    }
}
