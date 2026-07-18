package com.careerconnect.ai.policy.criteria;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.policy.EligibilityPolicy;
import com.careerconnect.ai.domain.value.EligibilityResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks that the student's CGPA meets or exceeds the drive's minimum requirement.
 * If minCgpa == 0.0, the criterion is not enforced.
 */
public class CgpaCriterion implements EligibilityPolicy {

    @Override
    public EligibilityResult evaluate(Student student, PlacementDrive drive) {
        List<String> reasons = new ArrayList<>();
        if (drive.getMinCgpa() > 0.0 && student.getCgpa() < drive.getMinCgpa()) {
            reasons.add(String.format(
                    "CGPA %.2f is below the minimum required CGPA of %.2f.",
                    student.getCgpa(), drive.getMinCgpa()
            ));
        }
        return EligibilityResult.of(reasons.isEmpty(), reasons);
    }
}
