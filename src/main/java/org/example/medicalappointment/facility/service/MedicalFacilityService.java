package org.example.medicalappointment.facility.service;

import org.example.medicalappointment.facility.dto.MedicalFacilityResponse;
import org.example.medicalappointment.facility.repository.MedicalFacilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalFacilityService {

    private final MedicalFacilityRepository facilityRepo;

    @Transactional(readOnly = true)
    public List<MedicalFacilityResponse> getFeaturedFacilities() {
        return facilityRepo.findByFeaturedTrueOrderByNameAsc().stream()
            .map(MedicalFacilityResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MedicalFacilityResponse> getAllFacilities() {
        return facilityRepo.findAll().stream()
            .map(MedicalFacilityResponse::fromEntity)
            .toList();
    }
}
