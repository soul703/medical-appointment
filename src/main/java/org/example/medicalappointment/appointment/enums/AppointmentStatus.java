package org.example.medicalappointment.appointment.enums;

/**
 * Enumeration of possible appointment lifecycle states.
 *
 * @see org.example.medicalappointment.appointment.entity.Appointment
 */
public enum AppointmentStatus {
    /** Newly created, awaiting doctor confirmation. */
    PENDING,
    /** Doctor has confirmed the appointment. */
    CONFIRMED,
    /** Cancelled by patient, doctor, or system. */
    CANCELLED,
    /** Examination completed and medical record created. */
    COMPLETED,
    /** Patient did not attend the scheduled appointment. */
    NO_SHOW
}
