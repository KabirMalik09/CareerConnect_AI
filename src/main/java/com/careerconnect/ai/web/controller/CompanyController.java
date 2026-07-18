package com.careerconnect.ai.web.controller;

import com.careerconnect.ai.domain.entity.Company;
import com.careerconnect.ai.service.CompanyService;
import com.careerconnect.ai.web.dto.request.CreateCompanyRequest;
import com.careerconnect.ai.web.dto.response.CompanyResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for Company resources.
 */
@Slf4j
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    /**
     * POST /api/companies
     * Create a new company.
     */
    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(@Valid @RequestBody CreateCompanyRequest request) {
        Company company = companyService.createCompany(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(CompanyResponse.from(company));
    }

    /**
     * GET /api/companies/{companyId}
     * Retrieve a company by ID.
     */
    @GetMapping("/{companyId}")
    public ResponseEntity<CompanyResponse> getCompany(@PathVariable String companyId) {
        Company company = companyService.getCompany(companyId);
        return ResponseEntity.ok(CompanyResponse.from(company));
    }

    /**
     * GET /api/companies
     * List all companies.
     */
    @GetMapping
    public ResponseEntity<List<CompanyResponse>> getAllCompanies() {
        List<CompanyResponse> responses = companyService.getAllCompanies().stream()
                .map(CompanyResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
}
