package com.careerconnect.ai.domain.entity;

import lombok.Getter;

import java.util.HashSet;
import java.util.Set;

/**
 * Student entity. All fields are private; state changes go through validated methods.
 */
@Getter
public class Student {

    private final String id;
    private String name;
    private String email;
    private String programme;
    private int graduationYear;
    private double cgpa;
    private int activeBacklogs;
    private Set<String> skills;

    public Student(String id, String name, String email, String programme,
                   int graduationYear, double cgpa, int activeBacklogs, Set<String> skills) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.programme = programme;
        this.graduationYear = graduationYear;
        this.cgpa = cgpa;
        this.activeBacklogs = activeBacklogs;
        this.skills = skills != null ? new HashSet<>(skills) : new HashSet<>();
    }

    /**
     * Updates all mutable profile fields atomically. Validation of the values
     * is performed by StudentService before calling this method.
     */
    public void updateProfile(String name, String programme, int graduationYear,
                              double cgpa, int activeBacklogs, Set<String> skills) {
        this.name = name;
        this.programme = programme;
        this.graduationYear = graduationYear;
        this.cgpa = cgpa;
        this.activeBacklogs = activeBacklogs;
        this.skills = skills != null ? new HashSet<>(skills) : new HashSet<>();
    }

    public Set<String> getSkills() {
        return java.util.Collections.unmodifiableSet(skills);
    }

    @Override
    public String toString() {
        return "Student{id='" + id + "', name='" + name + "', email='" + email + "'}";
    }
}
