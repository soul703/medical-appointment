package org.example.medicalappointment.facility.controller;

import org.example.medicalappointment.common.ApiResponse;
import org.example.medicalappointment.facility.dto.MedicalFacilityResponse;
import org.example.medicalappointment.facility.service.MedicalFacilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/facilities")
@RequiredArgsConstructor
public class MedicalFacilityController {

    private final MedicalFacilityService facilityService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicalFacilityResponse>>> getAllFacilities() {
        List<MedicalFacilityResponse> facilities = facilityService.getAllFacilities();
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy danh sách cơ sở y tế thành công", facilities));
    }

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<MedicalFacilityResponse>>> getFeaturedFacilities() {
        List<MedicalFacilityResponse> facilities = facilityService.getFeaturedFacilities();
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy danh sách cơ sở y tế nổi bật thành công", facilities));
    }
}
