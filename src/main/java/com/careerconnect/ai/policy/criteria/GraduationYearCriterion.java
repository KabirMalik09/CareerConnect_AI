package com.careerconnect.ai.policy.criteria;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks that the student's graduation year matches the drive's target graduation year.
 * If the drive's graduationYear is null, the criterion is not enforced.
 */
public class GraduationYearCriterion implements EligibilityPolicy {

    @Override
    public EligibilityResult evaluate(Student student, PlacementDrive drive) {
        List<String> reasons = new ArrayList<>();
        if (drive.getGraduationYear() != null && student.getGraduationYear() != drive.getGraduationYear()) {
            reasons.add(String.format(
                    "Graduation year %d does not match the required graduation year %d.",
                    student.getGraduationYear(), drive.getGraduationYear()
            ));
        }
        return EligibilityResult.of(reasons.isEmpty(), reasons);
    }
}
