package com.careerconnect.ai.repository;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.enums.DriveStatus;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for PlacementDrive persistence.
 */
public interface DriveRepository {

    PlacementDrive save(PlacementDrive drive);

    Optional<PlacementDrive> findById(String id);

    List<PlacementDrive> findAll();

    List<PlacementDrive> findByCompanyId(String companyId);

    List<PlacementDrive> findByStatus(DriveStatus status);

    /**
     * Flexible filter — any null parameter is ignored.
     */
    List<PlacementDrive> findFiltered(String companyId, String role, DriveStatus status, String location);
}
