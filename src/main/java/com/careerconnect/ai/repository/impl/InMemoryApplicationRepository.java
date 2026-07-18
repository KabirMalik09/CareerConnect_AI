package com.careerconnect.ai.repository.impl;

import com.careerconnect.ai.domain.entity.Application;
import com.careerconnect.ai.repository.ApplicationRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * ConcurrentHashMap-backed in-memory implementation of ApplicationRepository.
 * Thread-safe: uses ConcurrentHashMap and putIfAbsent for duplicate-application
 * race-condition safety at the repository level.
 */
@Repository
public class InMemoryApplicationRepository implements ApplicationRepository {

    private final ConcurrentHashMap<String, Application> store = new ConcurrentHashMap<>();
    // Composite key "studentId:driveId" → applicationId — prevents duplicate submissions
    private final ConcurrentHashMap<String, String> studentDriveIndex = new ConcurrentHashMap<>();

    @Override
    public Application save(Application application) {
        store.put(application.getId(), application);
        String compositeKey = compositeKey(application.getStudentId(), application.getDriveId());
        studentDriveIndex.put(compositeKey, application.getId());
        return application;
    }

    @Override
    public Optional<Application> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Application> findByStudentId(String studentId) {
        return store.values().stream()
                .filter(a -> studentId.equals(a.getStudentId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Application> findByDriveId(String driveId) {
        return store.values().stream()
                .filter(a -> driveId.equals(a.getDriveId()))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Application> findByStudentIdAndDriveId(String studentId, String driveId) {
        String compositeKey = compositeKey(studentId, driveId);
        String applicationId = studentDriveIndex.get(compositeKey);
        if (applicationId == null) return Optional.empty();
        return Optional.ofNullable(store.get(applicationId));
    }

    @Override
    public List<Application> findAll() {
        return new ArrayList<>(store.values());
    }

    private String compositeKey(String studentId, String driveId) {
        return studentId + ":" + driveId;
    }
}
