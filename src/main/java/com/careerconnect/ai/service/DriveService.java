package com.careerconnect.ai.service;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.enums.DriveStatus;
import com.careerconnect.ai.repository.CompanyRepository;
import com.careerconnect.ai.repository.DriveRepository;
import com.careerconnect.ai.util.IdGenerator;
import com.careerconnect.ai.web.dto.request.CreateDriveRequest;
import com.careerconnect.ai.web.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriveService {

    private final DriveRepository driveRepository;
    private final CompanyRepository companyRepository;

    public PlacementDrive createDrive(CreateDriveRequest request) {
        log.info("Creating drive role={} for companyId={}", request.getRole(), request.getCompanyId());

        // Validate company exists
        companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", request.getCompanyId()));

        String id = IdGenerator.generateId("DRV");
        PlacementDrive drive = PlacementDrive.builder()
                .id(id)
                .companyId(request.getCompanyId())
                .role(request.getRole())
                .location(request.getLocation())
                .packageLpa(request.getPackageLpa())
                .deadline(request.getDeadline())
                .requiredSkills(request.getRequiredSkills())
                .minCgpa(request.getMinCgpa())
                .maxActiveBacklogs(request.getMaxActiveBacklogs())
                .allowedProgrammes(request.getAllowedProgrammes())
                .graduationYear(request.getGraduationYear())
                .status(request.getStatus() != null ? request.getStatus() : DriveStatus.OPEN)
                .build();

        PlacementDrive saved = driveRepository.save(drive);
        log.info("Drive created: id={}", saved.getId());
        return saved;
    }

    public PlacementDrive getDrive(String driveId) {
        log.info("Fetching drive id={}", driveId);
        return driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", driveId));
    }

    public List<PlacementDrive> listDrives(String companyId, String role, DriveStatus status, String location) {
        log.info("Listing drives companyId={}, role={}, status={}, location={}", companyId, role, status, location);
        return driveRepository.findFiltered(companyId, role, status, location);
    }
}
