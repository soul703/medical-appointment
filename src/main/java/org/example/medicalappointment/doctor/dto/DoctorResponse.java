package org.example.medicalappointment.doctor.dto;

import org.example.medicalappointment.doctor.entity.Doctor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DoctorResponse {
    private Long id;
    private String fullName;
    private SpecialtyResponse specialty;
    private Integer experienceYears;
    private BigDecimal consultationFee;
    private BigDecimal rating;
    private Integer totalReviews;
    private String avatarUrl;

    public static DoctorResponse fromEntity(Doctor doctor) {
        return DoctorResponse.builder()
            .id(doctor.getId())
            .fullName(doctor.getFullName())
            .specialty(SpecialtyResponse.fromEntity(doctor.getSpecialty()))
            .experienceYears(doctor.getExperienceYears())
            .consultationFee(doctor.getConsultationFee())
            .rating(doctor.getRating())
            .totalReviews(doctor.getTotalReviews())
            .avatarUrl(doctor.getAvatarUrl())
            .build();
    }
}
