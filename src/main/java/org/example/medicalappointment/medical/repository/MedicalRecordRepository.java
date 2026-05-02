package org.example.medicalappointment.medical.repository;

import org.example.medicalappointment.medical.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    @Query("""
        SELECT mr FROM MedicalRecord mr
        LEFT JOIN FETCH mr.appointment a
        LEFT JOIN FETCH a.doctor d
        LEFT JOIN FETCH d.specialty
        WHERE a.patient.id = :patientId
        ORDER BY mr.createdAt DESC
        """)
    List<MedicalRecord> findByPatientId(@Param("patientId") Long patientId);

    @Query("""
        SELECT mr FROM MedicalRecord mr
        LEFT JOIN FETCH mr.appointment a
        LEFT JOIN FETCH a.doctor d
        LEFT JOIN FETCH d.specialty
        WHERE a.id = :appointmentId
        """)
    Optional<MedicalRecord> findByAppointmentId(@Param("appointmentId") Long appointmentId);

    /**
     * Returns the most recent medical record per patient for a given doctor,
     * limited to the provided patient IDs (batch-friendly).
     */
    @Query("""
        SELECT mr FROM MedicalRecord mr
        JOIN mr.appointment a
        WHERE a.doctor.id = :doctorId
        AND a.patient.id IN :patientIds
        AND mr.createdAt = (
            SELECT MAX(mr2.createdAt) FROM MedicalRecord mr2
            JOIN mr2.appointment a2
            WHERE a2.doctor.id = :doctorId AND a2.patient.id = a.patient.id
        )
        """)
    List<MedicalRecord> findLatestByDoctorAndPatientIds(
        @Param("doctorId") Long doctorId,
        @Param("patientIds") Collection<Long> patientIds);
}
