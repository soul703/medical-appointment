package org.example.medicalappointment.doctor.repository;

import org.example.medicalappointment.doctor.entity.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query("""
        SELECT d FROM Doctor d
        LEFT JOIN FETCH d.specialty
        LEFT JOIN d.facility f
        WHERE d.user.status = org.example.medicalappointment.user.enums.UserStatus.ACTIVE
        AND (:specialtyId IS NULL OR d.specialty.id = :specialtyId)
        AND (:facilityId IS NULL OR f.id = :facilityId)
        AND (:region IS NULL OR LOWER(f.region) = LOWER(CAST(:region AS string)))
        AND (:minPrice IS NULL OR d.consultationFee >= :minPrice)
        AND (:maxPrice IS NULL OR d.consultationFee <= :maxPrice)
        AND (:keywordPattern IS NULL OR LOWER(d.fullName) LIKE CAST(:keywordPattern AS string))
        ORDER BY d.rating DESC, d.experienceYears DESC
        """)
    Page<Doctor> searchDoctorsAdvanced(
        @Param("specialtyId") Long specialtyId,
        @Param("facilityId") Long facilityId,
        @Param("region") String region,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("keywordPattern") String keywordPattern,
        Pageable pageable);

    @Query("""
        SELECT d FROM Doctor d
        LEFT JOIN FETCH d.specialty
        LEFT JOIN FETCH d.user
        LEFT JOIN FETCH d.facility
        WHERE d.id = :id
        """)
    Optional<Doctor> findByIdWithDetails(@Param("id") Long id);
}
