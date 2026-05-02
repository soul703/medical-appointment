package org.example.medicalappointment.doctor.repository;

import org.example.medicalappointment.doctor.entity.Specialty;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {

    @Query("""
        SELECT s FROM Specialty s
        LEFT JOIN Doctor d ON d.specialty.id = s.id
        LEFT JOIN Appointment a ON a.doctor.id = d.id
            AND a.status IN (org.example.medicalappointment.appointment.enums.AppointmentStatus.CONFIRMED,
                             org.example.medicalappointment.appointment.enums.AppointmentStatus.COMPLETED)
        GROUP BY s.id
        ORDER BY COUNT(a.id) DESC
        """)
    List<Specialty> findFeaturedSpecialties(Pageable pageable);
}
