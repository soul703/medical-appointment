package org.example.medicalappointment.appointment.dto;

import org.example.medicalappointment.appointment.entity.Appointment;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class AppointmentResponse {
    private Long id;
    private String appointmentCode;

    private Long doctorId;
    private String doctorName;
    private String specialty;

    private Long patientId;
    private String patientName;

    private LocalDate appointmentDate;
    private String timeSlot;        // Human-readable slot label, e.g. "09:00-10:00".
    private String timeSlotEnum;    // Canonical enum value, e.g. "SLOT_09_10".
    private BigDecimal consultationFee;
    private String status;
    private LocalDateTime createdAt;

    public static AppointmentResponse fromEntity(Appointment a) {
        return AppointmentResponse.builder()
            .id(a.getId())
            .appointmentCode(a.getAppointmentCode())
            .doctorId(a.getDoctor().getId())
            .doctorName(a.getDoctor().getFullName())
            .specialty(a.getDoctor().getSpecialty().getName())
            .patientId(a.getPatient().getId())
            .patientName(a.getPatient().getFullName())
            .appointmentDate(a.getAppointmentDate())
            .timeSlot(a.getTimeSlot().getDisplay())
            .timeSlotEnum(a.getTimeSlot().name())
            .consultationFee(a.getConsultationFee())
            .status(a.getStatus().name())
            .createdAt(a.getCreatedAt())
            .build();
    }
}
