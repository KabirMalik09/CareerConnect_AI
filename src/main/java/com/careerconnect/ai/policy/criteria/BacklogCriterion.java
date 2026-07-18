package com.careerconnect.ai.policy.criteria;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks that the student's active backlogs do not exceed the drive's allowed maximum.
 * If maxActiveBacklogs is negative, the criterion is not enforced.
 */
public class BacklogCriterion implements EligibilityPolicy {

    @Override
    public EligibilityResult evaluate(Student student, PlacementDrive drive) {
        List<String> reasons = new ArrayList<>();
        if (drive.getMaxActiveBacklogs() >= 0 && student.getActiveBacklogs() > drive.getMaxActiveBacklogs()) {
            reasons.add(String.format(
                    "Active backlogs (%d) exceed the maximum allowed (%d).",
                    student.getActiveBacklogs(), drive.getMaxActiveBacklogs()
            ));
        }
        return EligibilityResult.of(reasons.isEmpty(), reasons);
    }
}
