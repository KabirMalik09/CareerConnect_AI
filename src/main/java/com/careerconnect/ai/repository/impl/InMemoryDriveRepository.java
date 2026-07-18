package com.careerconnect.ai.repository.impl;

import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.enums.DriveStatus;
import com.careerconnect.ai.repository.DriveRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * ConcurrentHashMap-backed in-memory implementation of DriveRepository.
 */
@Repository
public class InMemoryDriveRepository implements DriveRepository {

    private final ConcurrentHashMap<String, PlacementDrive> store = new ConcurrentHashMap<>();

    @Override
    public PlacementDrive save(PlacementDrive drive) {
        store.put(drive.getId(), drive);
        return drive;
    }

    @Override
    public Optional<PlacementDrive> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<PlacementDrive> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<PlacementDrive> findByCompanyId(String companyId) {
        return store.values().stream()
                .filter(d -> companyId.equals(d.getCompanyId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<PlacementDrive> findByStatus(DriveStatus status) {
        return store.values().stream()
                .filter(d -> status == d.getStatus())
                .collect(Collectors.toList());
    }

    @Override
    public List<PlacementDrive> findFiltered(String companyId, String role, DriveStatus status, String location) {
        return store.values().stream()
                .filter(d -> companyId == null || companyId.equals(d.getCompanyId()))
                .filter(d -> role == null || d.getRole().toLowerCase(Locale.ROOT).contains(role.toLowerCase(Locale.ROOT)))
                .filter(d -> status == null || status == d.getStatus())
                .filter(d -> location == null || d.getLocation().toLowerCase(Locale.ROOT).contains(location.toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }
}
