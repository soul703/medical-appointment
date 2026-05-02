package org.example.medicalappointment.doctor.controller;

import org.example.medicalappointment.common.ApiResponse;
import org.example.medicalappointment.doctor.dto.SpecialtyResponse;
import org.example.medicalappointment.doctor.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/specialties")
@RequiredArgsConstructor
public class SpecialtyController {

    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SpecialtyResponse>>> getAllSpecialties() {
        List<SpecialtyResponse> specialties = doctorService.getAllSpecialties();
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy danh sách chuyên khoa thành công", specialties));
    }

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<SpecialtyResponse>>> getFeaturedSpecialties(
            @RequestParam(defaultValue = "10") int limit) {
        List<SpecialtyResponse> specialties = doctorService.getFeaturedSpecialties(limit);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy danh sách chuyên khoa nổi bật thành công", specialties));
    }
}
