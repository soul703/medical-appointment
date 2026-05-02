package org.example.medicalappointment.facility.repository;

import org.example.medicalappointment.facility.entity.MedicalFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalFacilityRepository extends JpaRepository<MedicalFacility, Long> {

    List<MedicalFacility> findByFeaturedTrueOrderByNameAsc();

    List<MedicalFacility> findByRegionIgnoreCase(String region);
}
