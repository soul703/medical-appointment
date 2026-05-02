package org.example.medicalappointment.appointment.repository;

import org.example.medicalappointment.appointment.entity.Appointment;
import org.example.medicalappointment.appointment.enums.AppointmentStatus;
import org.example.medicalappointment.appointment.enums.TimeSlot;
import org.example.medicalappointment.patient.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /**
     * Checks whether a doctor already has an active (non-cancelled) appointment at the given date and time slot.
     *
     * @param doctorId the doctor's ID
     * @param date     the appointment date
     * @param timeSlot the time slot to check
     * @return {@code true} if the slot is already booked
     */
    @Query("""
        SELECT COUNT(a) > 0 FROM Appointment a
        WHERE a.doctor.id = :doctorId
        AND a.appointmentDate = :date
        AND a.timeSlot = :timeSlot
        AND a.status IN ('PENDING', 'CONFIRMED')
        """)
    boolean existsActiveByDoctorAndSlot(
        @Param("doctorId") Long doctorId,
        @Param("date") LocalDate date,
        @Param("timeSlot") TimeSlot timeSlot);

    /** Returns patient appointments with doctor/specialty eagerly loaded for list rendering. */
    @Query("""
        SELECT a FROM Appointment a
        LEFT JOIN FETCH a.doctor d
        LEFT JOIN FETCH d.specialty
        WHERE a.patient.id = :patientId
        ORDER BY a.appointmentDate DESC, a.timeSlot DESC
        """)
    Page<Appointment> findByPatientId(
        @Param("patientId") Long patientId, Pageable pageable);

    /** Returns doctor appointments, optionally filtered by appointment status. */
    @Query("""
        SELECT a FROM Appointment a
        LEFT JOIN FETCH a.patient
        WHERE a.doctor.id = :doctorId
        AND (:status IS NULL OR a.status = :status)
        ORDER BY a.appointmentDate DESC, a.timeSlot DESC
        """)
    Page<Appointment> findByDoctorIdAndStatus(
        @Param("doctorId") Long doctorId,
        @Param("status") AppointmentStatus status,
        Pageable pageable);

    /** Returns distinct patients who have booked at least one appointment with the doctor. */
    @Query("""
        SELECT DISTINCT a.patient FROM Appointment a
        WHERE a.doctor.id = :doctorId
        """)
    Page<Patient> findPatientsByDoctorId(
        @Param("doctorId") Long doctorId, Pageable pageable);

    /** Returns all booked time slots for a doctor on a specific date. */
    @Query("""
        SELECT a.timeSlot FROM Appointment a
        WHERE a.doctor.id = :doctorId
        AND a.appointmentDate = :date
        AND a.status IN ('PENDING', 'CONFIRMED')
        """)
    List<TimeSlot> findBookedSlotsByDoctorAndDate(
        @Param("doctorId") Long doctorId,
        @Param("date") LocalDate date);

    /** Loads one appointment with patient, doctor, and specialty associations pre-fetched. */
    @Query("""
        SELECT a FROM Appointment a
        LEFT JOIN FETCH a.patient p
        LEFT JOIN FETCH a.doctor d
        LEFT JOIN FETCH d.specialty
        WHERE a.id = :id
        """)
    Optional<Appointment> findByIdWithDetails(@Param("id") Long id);

    /** Returns total appointment count, used for generating display-friendly appointment codes. */
    long count();
}
