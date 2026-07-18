package com.careerconnect.ai.repository;

import com.careerconnect.ai.domain.entity.Company;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for Company persistence.
 */
public interface CompanyRepository {

    Company save(Company company);

    Optional<Company> findById(String id);

    Optional<Company> findByName(String name);

    List<Company> findAll();
}
