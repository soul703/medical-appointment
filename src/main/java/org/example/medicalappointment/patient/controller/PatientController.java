package org.example.medicalappointment.patient.controller;

import org.example.medicalappointment.appointment.dto.AppointmentResponse;
import org.example.medicalappointment.appointment.service.AppointmentService;
import org.example.medicalappointment.common.ApiResponse;
import org.example.medicalappointment.medical.dto.MedicalRecordResponse;
import org.example.medicalappointment.medical.service.MedicalRecordService;
import org.example.medicalappointment.patient.dto.PatientProfileResponse;
import org.example.medicalappointment.patient.dto.UpdatePatientRequest;
import org.example.medicalappointment.patient.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Patient self-service endpoints for profile, appointments, and medical records.
 *
 * <p>All routes in this controller require {@code PATIENT} role.</p>
 */
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATIENT')")
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final MedicalRecordService medicalRecordService;

    /** Returns profile details for the authenticated patient. */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getMyProfile() {
        PatientProfileResponse profile = patientService.getCurrentPatientProfile();
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy thông tin cá nhân thành công", profile));
    }

    /** Updates profile details for the authenticated patient. */
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> updateMyProfile(
            @Valid @RequestBody UpdatePatientRequest request) {
        PatientProfileResponse updated = patientService.updateProfile(request);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Cập nhật thông tin thành công", updated));
    }

    /** Returns paginated appointments of the authenticated patient. */
    @GetMapping("/me/appointments")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getMyAppointments(
            @PageableDefault(size = 10) Pageable pageable) {
        Page<AppointmentResponse> appointments =
            appointmentService.getCurrentPatientAppointments(pageable);
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy danh sách lịch khám thành công", appointments));
    }

    /** Returns medical records belonging to the authenticated patient. */
    @GetMapping("/me/medical-records")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponse>>> getMyMedicalRecords() {
        List<MedicalRecordResponse> records = medicalRecordService.getMyMedicalRecords();
        return ResponseEntity.ok(ApiResponse.success(
            "SUCCESS",
            "Lấy hồ sơ bệnh án thành công", records));
    }

    /** Downloads a medical record as PDF. Only the record's patient can access. */
    @GetMapping("/me/medical-records/{id}/pdf")
    public ResponseEntity<byte[]> downloadRecordPdf(@PathVariable Long id) {
        byte[] pdfBytes = medicalRecordService.downloadRecordPdf(id);
        String fileName = medicalRecordService.getRecordPdfFileName(id);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + fileName + "\"")
            .body(pdfBytes);
    }
}
