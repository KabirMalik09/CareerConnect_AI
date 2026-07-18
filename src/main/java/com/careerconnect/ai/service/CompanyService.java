package com.careerconnect.ai.service;

import com.careerconnect.ai.domain.entity.Company;
import com.careerconnect.ai.repository.CompanyRepository;
import com.careerconnect.ai.util.IdGenerator;
import com.careerconnect.ai.web.dto.request.CreateCompanyRequest;
import com.careerconnect.ai.web.exception.DuplicateResourceException;
import com.careerconnect.ai.web.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public Company createCompany(CreateCompanyRequest request) {
        log.info("Creating company name={}", request.getName());

        companyRepository.findByName(request.getName()).ifPresent(existing -> {
            throw new DuplicateResourceException("DUPLICATE_COMPANY_NAME",
                    "A company named '" + request.getName() + "' already exists.");
        });

        String id = IdGenerator.generateId("COMP");
        Company company = new Company(id, request.getName(), request.getSector(), request.getDescription());
        Company saved = companyRepository.save(company);
        log.info("Company created: id={}", saved.getId());
        return saved;
    }

    public Company getCompany(String companyId) {
        log.info("Fetching company id={}", companyId);
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", companyId));
    }

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }
}
