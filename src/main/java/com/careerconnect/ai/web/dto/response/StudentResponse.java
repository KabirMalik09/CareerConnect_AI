package com.careerconnect.ai.web.dto.response;

import com.careerconnect.ai.domain.entity.Student;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@Builder
public class StudentResponse {

    private final String id;
    private final String name;
    private final String email;
    private final String programme;
    private final int graduationYear;
    private final double cgpa;
    private final int activeBacklogs;
    private final Set<String> skills;

    public static StudentResponse from(Student student) {
        return StudentResponse.builder()
                .id(student.getId())
                .name(student.getName())
                .email(student.getEmail())
                .programme(student.getProgramme())
                .graduationYear(student.getGraduationYear())
                .cgpa(student.getCgpa())
                .activeBacklogs(student.getActiveBacklogs())
                .skills(student.getSkills())
                .build();
    }
}
