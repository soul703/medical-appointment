package org.example.medicalappointment.doctor.dto;

import org.example.medicalappointment.doctor.entity.Doctor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DoctorDetailResponse {
    private Long id;
    private String fullName;
    private String email;
    private SpecialtyResponse specialty;
    private String phone;
    private Integer experienceYears;
    private String biography;
    private BigDecimal consultationFee;
    private BigDecimal rating;
    private Integer totalReviews;
    private String avatarUrl;
    private String trainingProcess;
    private String achievements;
    private String managedSpecialties;
    private String status;  // User account state, e.g. ACTIVE or LOCKED.

    public static DoctorDetailResponse fromEntity(Doctor doctor) {
        return DoctorDetailResponse.builder()
            .id(doctor.getId())
            .fullName(doctor.getFullName())
            .email(doctor.getUser().getEmail())
            .specialty(SpecialtyResponse.fromEntity(doctor.getSpecialty()))
            .phone(doctor.getPhone())
            .experienceYears(doctor.getExperienceYears())
            .biography(doctor.getBiography())
            .consultationFee(doctor.getConsultationFee())
            .rating(doctor.getRating())
            .totalReviews(doctor.getTotalReviews())
            .avatarUrl(doctor.getAvatarUrl())
            .trainingProcess(doctor.getTrainingProcess())
            .achievements(doctor.getAchievements())
            .managedSpecialties(doctor.getManagedSpecialties())
            .status(doctor.getUser().getStatus().name())
            .build();
    }
}
