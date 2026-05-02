package org.example.medicalappointment.appointment.dto;

import org.example.medicalappointment.appointment.entity.Appointment;
import org.example.medicalappointment.doctor.entity.Doctor;
import org.example.medicalappointment.medical.entity.MedicalRecord;
import org.example.medicalappointment.patient.entity.Patient;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Comprehensive appointment detail DTO including nested patient, doctor,
 * and medical record information.
 *
 * <p>Used for the appointment detail view where all related entities
 * are presented in a single aggregated response.</p>
 */
@Data
@Builder
public class AppointmentDetailResponse {
    private Long id;
    private String appointmentCode;

    private PatientInfo patient;
    private DoctorInfo doctor;

    private LocalDate appointmentDate;
    private String timeSlot;
    private String symptoms;
    private String note;
    private String status;

    private String cancelledBy;
    private String cancelReason;

    private MedicalRecordInfo medicalRecord;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AppointmentDetailResponse fromEntity(Appointment a,
                                                        MedicalRecord record) {
        return AppointmentDetailResponse.builder()
            .id(a.getId())
            .appointmentCode(a.getAppointmentCode())
            .patient(PatientInfo.from(a.getPatient()))
            .doctor(DoctorInfo.from(a.getDoctor()))
            .appointmentDate(a.getAppointmentDate())
            .timeSlot(a.getTimeSlot().getDisplay())
            .symptoms(a.getSymptoms())
            .note(a.getNote())
            .status(a.getStatus().name())
            .cancelledBy(a.getCancelledBy() != null ? a.getCancelledBy().name() : null)
            .cancelReason(a.getCancelReason())
            .medicalRecord(record != null ? MedicalRecordInfo.from(record) : null)
            .createdAt(a.getCreatedAt())
            .updatedAt(a.getUpdatedAt())
            .build();
    }

    @Data
    @Builder
    public static class PatientInfo {
        private Long id;
        private String fullName;
        private String phone;
        private LocalDate dateOfBirth;
        private String gender;

        public static PatientInfo from(Patient p) {
            return PatientInfo.builder()
                .id(p.getId())
                .fullName(p.getFullName())
                .phone(p.getPhone())
                .dateOfBirth(p.getDateOfBirth())
                .gender(p.getGender() != null ? p.getGender().name() : null)
                .build();
        }
    }

    @Data
    @Builder
    public static class DoctorInfo {
        private Long id;
        private String fullName;
        private String specialty;
        private String phone;
        private Integer experienceYears;

        public static DoctorInfo from(Doctor d) {
            return DoctorInfo.builder()
                .id(d.getId())
                .fullName(d.getFullName())
                .specialty(d.getSpecialty().getName())
                .phone(d.getPhone())
                .experienceYears(d.getExperienceYears())
                .build();
        }
    }

    @Data
    @Builder
    public static class MedicalRecordInfo {
        private Long id;
        private String diagnosis;
        private String prescription;
        private String doctorNote;
        private LocalDate followUpDate;
        private LocalDateTime createdAt;

        public static MedicalRecordInfo from(MedicalRecord r) {
            return MedicalRecordInfo.builder()
                .id(r.getId())
                .diagnosis(r.getDiagnosis())
                .prescription(r.getPrescription())
                .doctorNote(r.getDoctorNote())
                .followUpDate(r.getFollowUpDate())
                .createdAt(r.getCreatedAt())
                .build();
        }
    }
}
