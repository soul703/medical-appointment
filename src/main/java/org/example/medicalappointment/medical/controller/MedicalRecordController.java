package org.example.medicalappointment.medical.controller;

import org.example.medicalappointment.common.ApiResponse;
import org.example.medicalappointment.medical.dto.CreateMedicalRecordRequest;
import org.example.medicalappointment.medical.dto.MedicalRecordResponse;
import org.example.medicalappointment.medical.dto.SendMedicalRecordEmailRequest;
import org.example.medicalappointment.medical.service.MedicalRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Doctor-only API for managing medical records, PDF generation, and email delivery.
 */
@RestController
@RequestMapping("/api/doctors/me/medical-records")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    /**
     * Creates a medical record for a confirmed appointment.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<MedicalRecordResponse>> createRecord(
            @Valid @RequestBody CreateMedicalRecordRequest request) {
        MedicalRecordResponse record = medicalRecordService.createRecord(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(
                "MEDICAL_RECORD_CREATED",
                "Gửi kết quả khám thành công",
                record));
    }

    /**
     * Sends a medical record as PDF attachment to the specified email.
     * PDF is also saved to disk for later retrieval.
     */
    @PostMapping("/{id}/send-email")
    public ResponseEntity<ApiResponse<Void>> sendRecordByEmail(
            @PathVariable Long id,
            @Valid @RequestBody SendMedicalRecordEmailRequest request) {
        medicalRecordService.sendRecordByEmail(id, request.getRecipientEmail());
        return ResponseEntity.ok(ApiResponse.success(
            "EMAIL_SENT",
            "Gửi email kết quả khám thành công",
            null));
    }

    /**
     * Downloads the medical record as a PDF file.
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] pdfBytes = medicalRecordService.downloadRecordPdf(id);
        String fileName = medicalRecordService.getRecordPdfFileName(id);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + fileName + "\"")
            .body(pdfBytes);
    }
}
