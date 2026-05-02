package org.example.medicalappointment.patient.service;

import org.example.medicalappointment.exception.ResourceNotFoundException;
import org.example.medicalappointment.patient.dto.PatientProfileResponse;
import org.example.medicalappointment.patient.dto.UpdatePatientRequest;
import org.example.medicalappointment.patient.entity.Patient;
import org.example.medicalappointment.patient.repository.PatientRepository;
import org.example.medicalappointment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages patient profile retrieval and updates for the authenticated patient.
 */
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepo;
    private final SecurityUtils securityUtils;

    /**
     * Returns profile information for the currently authenticated patient.
     */
    @Transactional(readOnly = true)
    public PatientProfileResponse getCurrentPatientProfile() {
        Long currentUserId = securityUtils.getCurrentUserId();
        Patient patient = patientRepo.findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy thông tin bệnh nhân"));
        return PatientProfileResponse.fromEntity(patient);
    }

    /**
     * Updates the current patient's profile using partial update semantics.
     */
    @Transactional
    public PatientProfileResponse updateProfile(UpdatePatientRequest request) {
        Long currentUserId = securityUtils.getCurrentUserId();
        Patient patient = patientRepo.findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy thông tin bệnh nhân"));

        // Apply only fields explicitly provided in the request payload.
        if (request.getFullName() != null) patient.setFullName(request.getFullName());
        if (request.getPhone() != null) patient.setPhone(request.getPhone());
        if (request.getDateOfBirth() != null) patient.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender() != null) patient.setGender(request.getGender());
        if (request.getAddress() != null) patient.setAddress(request.getAddress());
        if (request.getAvatarUrl() != null) patient.setAvatarUrl(request.getAvatarUrl());

        patient = patientRepo.save(patient);
        return PatientProfileResponse.fromEntity(patient);
    }
}
