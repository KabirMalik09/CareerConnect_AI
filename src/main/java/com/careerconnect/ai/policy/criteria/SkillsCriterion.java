package com.careerconnect.ai.policy.criteria;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Checks that the student possesses all skills required by the drive.
 * Comparison is case-insensitive. If no required skills are specified, criterion is not enforced.
 */
public class SkillsCriterion implements EligibilityPolicy {

    @Override
    public EligibilityResult evaluate(Student student, PlacementDrive drive) {
        List<String> reasons = new ArrayList<>();

        Set<String> required = drive.getRequiredSkills();
        if (required == null || required.isEmpty()) {
            return EligibilityResult.of(true, reasons);
        }

        Set<String> studentSkillsLower = student.getSkills().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        List<String> missingSkills = required.stream()
                .filter(skill -> !studentSkillsLower.contains(skill.toLowerCase()))
                .sorted()
                .collect(Collectors.toList());

        if (!missingSkills.isEmpty()) {
            reasons.add(String.format(
                    "Missing required skills: %s.", missingSkills
            ));
        }

        return EligibilityResult.of(reasons.isEmpty(), reasons);
    }
}
