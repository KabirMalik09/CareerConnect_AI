package com.careerconnect.ai.domain.entity;

import lombok.Getter;

/**
 * Company entity. Immutable after creation — company details do not change.
 */
@Getter
public class Company {

    private final String id;
    private final String name;
    private final String sector;
    private final String description;

    public Company(String id, String name, String sector, String description) {
        this.id = id;
        this.name = name;
        this.sector = sector;
        this.description = description;
    }

    @Override
    public String toString() {
        return "Company{id='" + id + "', name='" + name + "', sector='" + sector + "'}";
    }
}
