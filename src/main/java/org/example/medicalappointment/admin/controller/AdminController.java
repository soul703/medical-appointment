package org.example.medicalappointment.admin.controller;

import org.example.medicalappointment.admin.dto.CreateDoctorRequest;
import org.example.medicalappointment.admin.dto.LockUserRequest;
import org.example.medicalappointment.admin.dto.UserListItemResponse;
import org.example.medicalappointment.admin.service.AdminService;
import org.example.medicalappointment.appointment.dto.AppointmentResponse;
import org.example.medicalappointment.common.ApiResponse;
import org.example.medicalappointment.user.enums.UserRole;
import org.example.medicalappointment.user.enums.UserStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for administrative operations.
 *
 * <p>Provides endpoints for system-wide user management including
 * doctor account provisioning and user account status control.
 * All endpoints require {@code ADMIN} role authorization.</p>
 *
 * @see AdminService
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    /**
     * Creates a new doctor account with associated user credentials and doctor profile.
     *
     * @param request the doctor registration payload containing credentials and profile data
     * @return {@code 201 Created} with the newly created doctor's user ID
     */
    @PostMapping("/doctors")
    public ResponseEntity<ApiResponse<Map<String, Long>>> createDoctor(
            @Valid @RequestBody CreateDoctorRequest request) {
        Long doctorId = adminService.createDoctor(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(
                "DOCTOR_CREATED",
                "Tạo tài khoản bác sĩ thành công",
                Map.of("doctorId", doctorId)));
    }

    /**
     * Retrieves a paginated list of all users with optional filtering by role and status.
     *
     * @param role     optional filter by {@link UserRole}
     * @param status   optional filter by {@link UserStatus}
     * @param pageable pagination parameters (default page size: 20)
     * @return {@code 200 OK} with a page of {@link UserListItemResponse}
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserListItemResponse>>> getAllUsers(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) UserStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<UserListItemResponse> users =
            adminService.getAllUsers(role, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS","Lấy danh sách users thành công",users));
    }

    /**
     * Locks a user account, preventing login and system access.
     * Applicable to both {@code PATIENT} and {@code DOCTOR} accounts.
     *
     * @param id the user ID to lock
     * @return {@code 200 OK} on successful lock
     * @throws org.example.medicalappointment.exception.BusinessException if the target is an admin account or already locked
     */
    @PutMapping("/users/{id}/lock")
    public ResponseEntity<ApiResponse<Void>> lockUser(
            @PathVariable Long id,
            @Valid @RequestBody LockUserRequest request) {
        adminService.lockUser(id, request.getReason());
        return ResponseEntity.ok(ApiResponse.success(
            "USER_LOCKED",
            "Đã khóa tài khoản",
            null));
    }

    /**
     * Unlocks a previously locked user account, restoring system access.
     *
     * @param id the user ID to unlock
     * @return {@code 200 OK} on successful unlock
     * @throws org.example.medicalappointment.exception.BusinessException if the account is already active
     */
    @PutMapping("/users/{id}/unlock")
    public ResponseEntity<ApiResponse<Void>> unlockUser(@PathVariable Long id) {
        adminService.unlockUser(id);
        return ResponseEntity.ok(ApiResponse.success(
            "USER_UNLOCKED",
            "Đã mở khóa tài khoản",
            null));
    }

    /**
     * Retrieves paginated appointments for a specific patient.
     */
    @GetMapping("/patients/{patientId}/appointments")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getPatientAppointments(
            @PathVariable Long patientId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AppointmentResponse> appointments =
            adminService.getAppointmentsByPatientId(patientId, pageable);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS", "Lấy danh sách lịch khám của bệnh nhân thành công", appointments));
    }

    /**
     * Retrieves paginated appointments for a specific doctor.
     */
    @GetMapping("/doctors/{doctorId}/appointments")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getDoctorAppointments(
            @PathVariable Long doctorId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AppointmentResponse> appointments =
            adminService.getAppointmentsByDoctorId(doctorId, pageable);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS", "Lấy danh sách lịch khám của bác sĩ thành công", appointments));
    }
}
