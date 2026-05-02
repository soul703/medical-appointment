package org.example.medicalappointment.doctor.dto;

import org.example.medicalappointment.patient.entity.Patient;
import org.example.medicalappointment.patient.enums.Gender;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class PatientSummaryResponse {
    private Long id;
    private String fullName;
    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String latestDiagnosis;
    private String latestDiagnosisDetail;

    public static PatientSummaryResponse fromEntity(Patient patient) {
        return PatientSummaryResponse.builder()
            .id(patient.getId())
            .fullName(patient.getFullName())
            .phone(patient.getPhone())
            .dateOfBirth(patient.getDateOfBirth())
            .gender(patient.getGender())
            .address(patient.getAddress())
            .build();
    }

    public static PatientSummaryResponse fromEntity(Patient patient,
                                                     String latestDiagnosis,
                                                     String latestDiagnosisDetail) {
        return PatientSummaryResponse.builder()
            .id(patient.getId())
            .fullName(patient.getFullName())
            .phone(patient.getPhone())
            .dateOfBirth(patient.getDateOfBirth())
            .gender(patient.getGender())
            .address(patient.getAddress())
            .latestDiagnosis(latestDiagnosis)
            .latestDiagnosisDetail(latestDiagnosisDetail)
            .build();
    }
}
