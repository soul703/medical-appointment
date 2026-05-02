package org.example.medicalappointment.medical.dto;

import org.example.medicalappointment.appointment.entity.Appointment;
import org.example.medicalappointment.medical.entity.MedicalRecord;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class MedicalRecordResponse {
    private Long id;
    private Long appointmentId;
    private String appointmentCode;
    private LocalDate appointmentDate;
    private String doctorName;
    private String specialty;
    private String diagnosis;
    private String prescription;
    private String doctorNote;
    private LocalDate followUpDate;
    private LocalDateTime createdAt;

    public static MedicalRecordResponse fromEntity(MedicalRecord r) {
        Appointment a = r.getAppointment();
        return MedicalRecordResponse.builder()
            .id(r.getId())
            .appointmentId(a.getId())
            .appointmentCode(a.getAppointmentCode())
            .appointmentDate(a.getAppointmentDate())
            .doctorName(a.getDoctor().getFullName())
            .specialty(a.getDoctor().getSpecialty().getName())
            .diagnosis(r.getDiagnosis())
            .prescription(r.getPrescription())
            .doctorNote(r.getDoctorNote())
            .followUpDate(r.getFollowUpDate())
            .createdAt(r.getCreatedAt())
            .build();
    }
}
