package com.careerconnect.ai.service;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.value.EligibilityResult;
import com.careerconnect.ai.policy.EligibilityPolicy;
import com.careerconnect.ai.repository.DriveRepository;
import com.careerconnect.ai.repository.StudentRepository;
import com.careerconnect.ai.web.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EligibilityService {

    private final StudentRepository studentRepository;
    private final DriveRepository driveRepository;
    private final EligibilityPolicy eligibilityPolicy;

    /**
     * Evaluates eligibility for a student against a drive.
     * Both student and drive must exist.
     *
     * @param studentId the student ID
     * @param driveId   the drive ID
     * @return the deterministic EligibilityResult
     */
    public EligibilityResult evaluate(String studentId, String driveId) {
        log.info("Evaluating eligibility: studentId={}, driveId={}", studentId, driveId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", driveId));

        EligibilityResult result = eligibilityPolicy.evaluate(student, drive);
        log.info("Eligibility result for studentId={}, driveId={}: eligible={}", studentId, driveId, result.isEligible());
        return result;
    }
}
