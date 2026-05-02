package org.example.medicalappointment.patient.dto;

import org.example.medicalappointment.patient.entity.Patient;
import org.example.medicalappointment.patient.enums.Gender;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * API response model for patient profile data.
 *
 * <p>Exposes only safe profile attributes and never leaks credential fields.</p>
 */
@Data
@Builder
public class PatientProfileResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String avatarUrl;

    public static PatientProfileResponse fromEntity(Patient patient) {
        return PatientProfileResponse.builder()
            .id(patient.getId())
            .email(patient.getUser().getEmail())
            .fullName(patient.getFullName())
            .phone(patient.getPhone())
            .dateOfBirth(patient.getDateOfBirth())
            .gender(patient.getGender())
            .address(patient.getAddress())
            .avatarUrl(patient.getAvatarUrl())
            .build();
    }
}
