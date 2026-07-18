package com.careerconnect.ai;

import com.careerconnect.ai.domain.entity.Company;
import com.careerconnect.ai.domain.entity.PlacementDrive;
import com.careerconnect.ai.domain.entity.Student;
import com.careerconnect.ai.domain.enums.DriveStatus;
import com.careerconnect.ai.repository.CompanyRepository;
import com.careerconnect.ai.repository.DriveRepository;
import com.careerconnect.ai.repository.StudentRepository;
import com.careerconnect.ai.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@SpringBootApplication
@RequiredArgsConstructor
public class CareerConnectAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareerConnectAiApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(
            CompanyRepository companyRepository,
            DriveRepository driveRepository,
            StudentRepository studentRepository) {
        return args -> {
            log.info("=== Seeding demo data ===");

            // Create demo company
            String companyId = IdGenerator.generateId("COMP");
            Company google = new Company(companyId, "Google India", "Technology",
                    "Global technology leader focused on search, cloud, and AI.");
            companyRepository.save(google);
            log.info("Created company: {} ({})", google.getName(), google.getId());

            // Create demo drive
            String driveId = IdGenerator.generateId("DRV");
            PlacementDrive drive = PlacementDrive.builder()
                    .id(driveId)
                    .companyId(companyId)
                    .role("Software Engineer")
                    .location("Bengaluru, India")
                    .packageLpa(18.0)
                    .deadline(LocalDateTime.now().plusDays(30))
                    .requiredSkills(Set.of("Java", "Spring Boot", "SQL"))
                    .minCgpa(7.5)
                    .maxActiveBacklogs(0)
                    .allowedProgrammes(Set.of("B.Tech", "M.Tech", "B.E"))
                    .graduationYear(2025)
                    .status(DriveStatus.OPEN)
                    .build();
            driveRepository.save(drive);
            log.info("Created drive: {} for {} ({})", drive.getRole(), google.getName(), drive.getId());

            // Create demo student
            String studentId = IdGenerator.generateId("STU");
            Student student = new Student(studentId, "Alice Johnson", "alice@example.com",
                    "B.Tech", 2025, 8.2, 0, Set.of("Java", "Spring Boot", "SQL", "Docker"));
            studentRepository.save(student);
            log.info("Created student: {} ({})", student.getName(), student.getId());

            log.info("=== Seed data complete. Company: {}, Drive: {}, Student: {} ===",
                    companyId, driveId, studentId);
            log.info("=== CareerConnect AI is running on http://localhost:8080 ===");
        };
    }
}
