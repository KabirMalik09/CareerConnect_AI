package com.careerconnect.ai.repository;

import com.careerconnect.ai.domain.entity.Application;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for Application persistence.
 */
public interface ApplicationRepository {

    Application save(Application application);

    Optional<Application> findById(String id);

    List<Application> findByStudentId(String studentId);

    List<Application> findByDriveId(String driveId);

    /**
     * Check if a student already has an application for a specific drive.
     */
    Optional<Application> findByStudentIdAndDriveId(String studentId, String driveId);

    List<Application> findAll();
    
}
