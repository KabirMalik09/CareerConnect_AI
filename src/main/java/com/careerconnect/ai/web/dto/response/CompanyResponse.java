package com.careerconnect.ai.web.dto.response;

import com.careerconnect.ai.domain.entity.Company;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CompanyResponse {

    private final String id;
    private final String name;
    private final String sector;
    private final String description;

    public static CompanyResponse from(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .sector(company.getSector())
                .description(company.getDescription())
                .build();
    }
}
