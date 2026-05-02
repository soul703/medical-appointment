package org.example.medicalappointment.appointment.entity;

import org.example.medicalappointment.appointment.enums.AppointmentStatus;
import org.example.medicalappointment.appointment.enums.TimeSlot;
import org.example.medicalappointment.doctor.entity.Doctor;
import org.example.medicalappointment.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * JPA entity representing a medical appointment between a patient and a doctor.
 *
 * <p>Implements a Rich Domain Model pattern where state transition logic resides
 * within the entity rather than the service layer.</p>
 *
 * <p>State machine:</p>
 * <pre>
 * PENDING --> CONFIRMED --> COMPLETED
 *    |            |
 *    +--> CANCELLED <--+
 * </pre>
 *
 * @see AppointmentStatus
 */
@Entity
@Table(name = "appointments")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "appointment_code", unique = true, nullable = false, length = 20)
    private String appointmentCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_slot", nullable = false, length = 20)
    private TimeSlot timeSlot;

    @Column(columnDefinition = "TEXT")
    private String symptoms;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "consultation_fee", precision = 10, scale = 2)
    private BigDecimal consultationFee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancelled_by", length = 20)
    private CancelledBy cancelledBy;

    @Column(name = "cancel_reason", length = 500)
    private String cancelReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ------------------------------ State transitions ------------------------------

    /**
     * Transitions the appointment from {@code PENDING} to {@code CONFIRMED}.
     *
     * @throws IllegalStateException if the current status is not {@code PENDING}
     */
    public void confirm() {
        if (this.status != AppointmentStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Không thể xác nhận lịch ở trạng thái %s", status));
        }
        this.status = AppointmentStatus.CONFIRMED;
    }

    /**
     * Cancels the appointment, recording who initiated and why.
     * Cannot cancel appointments that are already {@code COMPLETED} or {@code CANCELLED}.
     *
     * @param by     the party initiating the cancellation
     * @param reason the cancellation reason
     * @throws IllegalStateException if the appointment is in a terminal state
     */
    public void cancel(CancelledBy by, String reason) {
        if (this.status == AppointmentStatus.COMPLETED ||
            this.status == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException(
                String.format("Không thể hủy lịch ở trạng thái %s", status));
        }
        this.status = AppointmentStatus.CANCELLED;
        this.cancelledBy = by;
        this.cancelReason = reason;
    }

    /**
     * Transitions the appointment from {@code CONFIRMED} to {@code COMPLETED}.
     * Typically invoked after the doctor creates a medical record.
     *
     * @throws IllegalStateException if the current status is not {@code CONFIRMED}
     */
    public void markCompleted() {
        if (this.status != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException(
                "Chỉ lịch đã xác nhận mới có thể đánh dấu hoàn thành");
        }
        this.status = AppointmentStatus.COMPLETED;
    }

    /**
     * Checks whether the appointment is in a state that allows patient-initiated cancellation.
     *
     * @return {@code true} if status is {@code PENDING} or {@code CONFIRMED}
     */
    public boolean canBeCancelledByPatient() {
        return status == AppointmentStatus.PENDING ||
               status == AppointmentStatus.CONFIRMED;
    }

    /**
     * Determines whether the appointment has reached a terminal (final) state.
     *
     * @return {@code true} if status is {@code CANCELLED}, {@code COMPLETED}, or {@code NO_SHOW}
     */
    public boolean isTerminal() {
        return status == AppointmentStatus.CANCELLED ||
               status == AppointmentStatus.COMPLETED ||
               status == AppointmentStatus.NO_SHOW;
    }

    public enum CancelledBy {
        PATIENT, DOCTOR, SYSTEM
    }
}
