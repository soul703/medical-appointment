package org.example.medicalappointment.doctor.controller;

import org.example.medicalappointment.appointment.dto.AppointmentResponse;
import org.example.medicalappointment.appointment.enums.AppointmentStatus;
import org.example.medicalappointment.appointment.service.AppointmentService;
import org.example.medicalappointment.common.ApiResponse;
import org.example.medicalappointment.doctor.dto.*;
import org.example.medicalappointment.doctor.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Exposes public doctor directory APIs and authenticated doctor self-service APIs.
 *
 * <p>Public endpoints support browsing and availability checks; protected endpoints
 * are limited to users with {@code DOCTOR} role.</p>
 */
@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    // -------------------------------- Public endpoints --------------------------------

    /** Lists doctors with optional filtering and pagination. */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<DoctorResponse>>> searchDoctors(
            @RequestParam(required = false) Long specialtyId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long facilityId,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<DoctorResponse> doctors =
            doctorService.searchDoctors(specialtyId, keyword, facilityId,
                region, minPrice, maxPrice, pageable);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy danh sách bác sĩ thành công", doctors));
    }

    /** Returns details for a specific doctor. */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctorDetailResponse>> getDoctor(
            @PathVariable Long id) {
        DoctorDetailResponse doctor = doctorService.getDoctorDetail(id);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy thông tin bác sĩ thành công", doctor));
    }

    /** Returns available slots for the given doctor and date. */
    @GetMapping("/{id}/available-slots")
    public ResponseEntity<ApiResponse<List<String>>> getAvailableSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<String> slots = doctorService.getAvailableSlots(id, date);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy khung giờ trống thành công", slots));
    }

    // ------------------------------ Doctor-only endpoints ------------------------------

    /** Returns profile details for the authenticated doctor. */
    @GetMapping("/me/profile")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<DoctorDetailResponse>> getMyProfile() {
        DoctorDetailResponse profile = doctorService.getMyProfile();
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy thông tin cá nhân thành công", profile));
    }

    /**
     * Returns paginated appointments assigned to the authenticated doctor.
     */
    @GetMapping("/me/appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getMyAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<AppointmentResponse> appointments =
            appointmentService.getCurrentDoctorAppointments(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy danh sách lịch khám thành công", appointments));
    }

    /**
     * Returns paginated patients who have appointments with the authenticated doctor.
     */
    @GetMapping("/me/patients")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<Page<PatientSummaryResponse>>> getMyPatients(
            @PageableDefault(size = 10) Pageable pageable) {
        Page<PatientSummaryResponse> patients = doctorService.getMyPatients(pageable);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy danh sách bệnh nhân thành công", patients));
    }
}
