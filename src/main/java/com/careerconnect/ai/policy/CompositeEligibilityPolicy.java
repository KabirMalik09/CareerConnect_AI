package com.careerconnect.ai.policy;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.criteria.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite Strategy implementation that combines all individual eligibility criteria.
 *
 * Each criterion is evaluated independently; all failing reasons are aggregated into
 * a single EligibilityResult. This means the student sees ALL issues, not just the first one.
 *
 * The list of criteria is injected via the constructor, making this class fully testable
 * without the Spring context.
 */
@Component
public class CompositeEligibilityPolicy implements EligibilityPolicy {

    private final List<EligibilityPolicy> criteria;

    /**
     * Default constructor used by Spring — wires up the standard set of criteria.
     */
    public CompositeEligibilityPolicy() {
        this.criteria = List.of(
                new CgpaCriterion(),
                new BacklogCriterion(),
                new ProgrammeCriterion(),
                new GraduationYearCriterion(),
                new SkillsCriterion()
        );
    }

    /**
     * Constructor for testing — inject a custom list of criteria.
     */
    public CompositeEligibilityPolicy(List<EligibilityPolicy> criteria) {
        this.criteria = List.copyOf(criteria);
    }

    @Override
    public EligibilityResult evaluate(Student student, PlacementDrive drive) {
        List<String> allReasons = new ArrayList<>();

        for (EligibilityPolicy criterion : criteria) {
            EligibilityResult result = criterion.evaluate(student, drive);
            if (!result.isEligible()) {
                allReasons.addAll(result.getReasons());
            }
        }

        if (allReasons.isEmpty()) {
            return EligibilityResult.eligible();
        }
        return EligibilityResult.ineligible(allReasons);
    }
}
