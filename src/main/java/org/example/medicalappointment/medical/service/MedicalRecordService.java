package org.example.medicalappointment.medical.service;

import jakarta.mail.MessagingException;
import org.example.medicalappointment.appointment.entity.Appointment;
import org.example.medicalappointment.appointment.enums.AppointmentStatus;
import org.example.medicalappointment.appointment.repository.AppointmentRepository;
import org.example.medicalappointment.exception.BusinessException;
import org.example.medicalappointment.exception.ResourceNotFoundException;
import org.example.medicalappointment.medical.dto.CreateMedicalRecordRequest;
import org.example.medicalappointment.medical.dto.MedicalRecordResponse;
import org.example.medicalappointment.medical.entity.MedicalRecord;
import org.example.medicalappointment.medical.repository.MedicalRecordRepository;
import org.example.medicalappointment.security.SecurityUtils;
import org.example.medicalappointment.user.enums.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Handles medical record lifecycle: creation, retrieval, PDF generation, and email delivery.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalRecordService {

    private final MedicalRecordRepository recordRepo;
    private final AppointmentRepository appointmentRepo;
    private final PdfGeneratorService pdfGeneratorService;
    private final EmailService emailService;
    private final SecurityUtils securityUtils;

    /**
     * Creates a medical record for a confirmed appointment owned by the current doctor.
     * Transitions the appointment to COMPLETED.
     */
    @Transactional
    public MedicalRecordResponse createRecord(CreateMedicalRecordRequest request) {
        Appointment appointment = appointmentRepo
            .findByIdWithDetails(request.getAppointmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch khám"));

        Long currentDoctorId = securityUtils.getCurrentUserId();
        if (!appointment.getDoctor().getId().equals(currentDoctorId)) {
            throw new BusinessException("FORBIDDEN",
                "Bạn không có quyền tạo hồ sơ cho lịch này");
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("INVALID_STATE",
                "Chỉ tạo hồ sơ được cho lịch đã xác nhận");
        }

        MedicalRecord record = MedicalRecord.builder()
            .appointment(appointment)
            .diagnosis(request.getDiagnosis())
            .prescription(request.getPrescription())
            .doctorNote(request.getDoctorNote())
            .followUpDate(request.getFollowUpDate())
            .build();
        record = recordRepo.save(record);

        appointment.markCompleted();
        appointmentRepo.save(appointment);

        log.info("Medical record created for appointment {} by doctor {}",
            appointment.getAppointmentCode(), currentDoctorId);

        return MedicalRecordResponse.fromEntity(record);
    }

    /**
     * Returns all medical records that belong to the current patient.
     */
    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getMyMedicalRecords() {
        Long patientId = securityUtils.getCurrentUserId();
        return recordRepo.findByPatientId(patientId).stream()
            .map(MedicalRecordResponse::fromEntity)
            .toList();
    }

    /**
     * Generates a PDF, saves it to disk, sends it via email.
     * Only the record's doctor can trigger this.
     */
    @Transactional(readOnly = true)
    public void sendRecordByEmail(Long recordId, String recipientEmail) {
        MedicalRecord record = loadRecordWithDetails(recordId);
        Appointment appointment = record.getAppointment();

        Long currentDoctorId = securityUtils.getCurrentUserId();
        if (!appointment.getDoctor().getId().equals(currentDoctorId)) {
            throw new BusinessException("FORBIDDEN",
                "Bạn không có quyền gửi hồ sơ này");
        }

        byte[] pdfBytes = pdfGeneratorService.generateAndSave(record);

        String subject = String.format("Kết quả khám bệnh - %s",
            appointment.getAppointmentCode());
        String body = String.format(
            "<div style='font-family:Arial,sans-serif;max-width:600px'>" +
            "<h2 style='color:#006699'>Kết quả khám bệnh</h2>" +
            "<p>Kính gửi <b>%s</b>,</p>" +
            "<p>Gửi bạn kết quả khám bệnh ngày <b>%s</b> với bác sĩ <b>%s</b> " +
            "- chuyên khoa <b>%s</b>.</p>" +
            "<p>Vui lòng xem file đính kèm để biết chi tiết chẩn đoán và đơn thuốc.</p>" +
            "<hr style='border-color:#eee'/>" +
            "<p style='color:#999;font-size:12px'>Email này được gửi tự động từ Hệ thống Đặt lịch Khám bệnh. " +
            "Vui lòng không trả lời email này.</p></div>",
            appointment.getPatient().getFullName(),
            appointment.getAppointmentDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            appointment.getDoctor().getFullName(),
            appointment.getDoctor().getSpecialty().getName());

        String fileName = "ket-qua-kham-" + appointment.getAppointmentCode() + ".pdf";

        try {
            emailService.sendEmailWithAttachment(recipientEmail, subject, body, fileName, pdfBytes);
        } catch (MessagingException e) {
            log.error("Failed to send medical record email to {}", recipientEmail, e);
            throw new BusinessException("EMAIL_SEND_FAILED",
                "Gửi email thất bại. Vui lòng thử lại sau");
        }

        log.info("Medical record {} sent to {} by doctor {}",
            recordId, recipientEmail, currentDoctorId);
    }

    /**
     * Returns PDF bytes for a medical record.
     * Accessible by the record's doctor or the record's patient.
     */
    @Transactional(readOnly = true)
    public byte[] downloadRecordPdf(Long recordId) {
        MedicalRecord record = loadRecordWithDetails(recordId);
        Appointment appointment = record.getAppointment();

        Long currentUserId = securityUtils.getCurrentUserId();
        UserRole role = UserRole.valueOf(securityUtils.getCurrentUserRole());

        boolean isOwnerDoctor = role == UserRole.DOCTOR
            && appointment.getDoctor().getId().equals(currentUserId);
        boolean isOwnerPatient = role == UserRole.PATIENT
            && appointment.getPatient().getId().equals(currentUserId);

        if (!isOwnerDoctor && !isOwnerPatient) {
            throw new BusinessException("FORBIDDEN", "Bạn không có quyền tải hồ sơ này");
        }

        return pdfGeneratorService.getOrGenerate(record);
    }

    /**
     * Returns the file name for the PDF of a medical record.
     */
    @Transactional(readOnly = true)
    public String getRecordPdfFileName(Long recordId) {
        MedicalRecord record = recordRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bệnh án"));
        Appointment apt = appointmentRepo.findByIdWithDetails(record.getAppointment().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch khám"));
        return "ket-qua-kham-" + apt.getAppointmentCode() + ".pdf";
    }

    // ================================ Internal ================================

    private MedicalRecord loadRecordWithDetails(Long recordId) {
        MedicalRecord record = recordRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bệnh án"));

        Appointment appointment = appointmentRepo.findByIdWithDetails(
                record.getAppointment().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch khám"));
        record.setAppointment(appointment);

        return record;
    }
}
