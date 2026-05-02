package org.example.medicalappointment.appointment.controller;

import org.example.medicalappointment.appointment.dto.*;
import org.example.medicalappointment.appointment.service.AppointmentService;
import org.example.medicalappointment.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for appointment lifecycle management.
 *
 * <p>Provides endpoints shared across {@code PATIENT} and {@code DOCTOR} roles
 * for creating, viewing, confirming, and cancelling medical appointments.
 * All endpoints require authentication.</p>
 *
 * @see AppointmentService
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * Creates a new appointment for the currently authenticated patient.
     * Restricted to {@code PATIENT} role only.
     *
     * @param request the appointment creation payload containing doctor, date, time slot, and symptoms
     * @return {@code 201 Created} with the created {@link AppointmentResponse}
     */
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> createAppointment(
            @Valid @RequestBody CreateAppointmentRequest request) {
        AppointmentResponse appointment = appointmentService.createAppointment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(
                "APPOINTMENT_CREATED",
                "Đặt lịch khám thành công",
                appointment));
    }

    /**
     * Retrieves the full detail of an appointment including patient, doctor, and medical record information.
     * Accessible by the appointment's patient, doctor, or any admin.
     *
     * @param id the appointment ID
     * @return {@code 200 OK} with {@link AppointmentDetailResponse}
     * @throws org.example.medicalappointment.exception.ResourceNotFoundException if the appointment does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AppointmentDetailResponse>> getAppointmentDetail(
            @PathVariable Long id) {
        AppointmentDetailResponse detail = appointmentService.getAppointmentDetail(id);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy chi tiết lịch khám thành công", detail));
    }

    /**
     * Cancels an existing appointment. Both the owning patient and the assigned doctor
     * are authorized to cancel, provided the appointment is in a cancellable state.
     *
     * @param id      the appointment ID to cancel
     * @param request the cancellation payload containing the reason
     * @return {@code 200 OK} with the updated {@link AppointmentResponse}
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @PathVariable Long id,
            @Valid @RequestBody CancelAppointmentRequest request) {
        AppointmentResponse response =
            appointmentService.cancelAppointment(id, request.getReason());
        return ResponseEntity.ok(ApiResponse.success(
            "APPOINTMENT_CANCELLED",
            "Hủy lịch khám thành công",
            response));
    }

    /**
     * Confirms a pending appointment. Restricted to {@code DOCTOR} role only.
     * Transitions the appointment status from {@code PENDING} to {@code CONFIRMED}.
     *
     * @param id the appointment ID to confirm
     * @return {@code 200 OK} with the updated {@link AppointmentResponse}
     */
    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> confirmAppointment(
            @PathVariable Long id) {
        AppointmentResponse response = appointmentService.confirmAppointment(id);
        return ResponseEntity.ok(ApiResponse.success(
            "APPOINTMENT_CONFIRMED",
            "Xác nhận lịch khám thành công",
            response));
    }
}
