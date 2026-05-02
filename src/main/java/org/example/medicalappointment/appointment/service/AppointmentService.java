package org.example.medicalappointment.appointment.service;

import org.example.medicalappointment.appointment.dto.*;
import org.example.medicalappointment.appointment.entity.Appointment;
import org.example.medicalappointment.appointment.enums.AppointmentStatus;
import org.example.medicalappointment.appointment.repository.AppointmentRepository;
import org.example.medicalappointment.doctor.entity.Doctor;
import org.example.medicalappointment.doctor.repository.DoctorRepository;
import org.example.medicalappointment.exception.BusinessException;
import org.example.medicalappointment.exception.ResourceNotFoundException;
import org.example.medicalappointment.medical.entity.MedicalRecord;
import org.example.medicalappointment.medical.repository.MedicalRecordRepository;
import org.example.medicalappointment.patient.entity.Patient;
import org.example.medicalappointment.patient.repository.PatientRepository;
import org.example.medicalappointment.security.SecurityUtils;
import org.example.medicalappointment.user.enums.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.UUID;

/**
 * Coordinates appointment lifecycle operations across booking, viewing, confirmation,
 * and cancellation use cases.
 *
 * <p>This service enforces ownership, role-based visibility, slot conflicts, and
 * state transitions while delegating transition rules to the domain entity.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepo;
    private final DoctorRepository doctorRepo;
    private final PatientRepository patientRepo;
    private final MedicalRecordRepository medicalRecordRepo;
    private final SecurityUtils securityUtils;

    /**
     * Creates a new appointment request for the currently authenticated patient.
     *
     * <p>The operation validates patient context, doctor availability, date validity,
     * and slot uniqueness before persisting a {@code PENDING} appointment.</p>
     */
    @Transactional
    public AppointmentResponse createAppointment(CreateAppointmentRequest request) {
        // Resolve current patient identity from the security context.
        Long currentUserId = securityUtils.getCurrentUserId();
        Patient patient = patientRepo.findById(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy thông tin bệnh nhân"));

        // Load doctor and ensure the account is eligible to receive appointments.
        Doctor doctor = doctorRepo.findByIdWithDetails(request.getDoctorId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy bác sĩ"));

        if (!doctor.getUser().isActive()) {
            throw new BusinessException("DOCTOR_UNAVAILABLE",
                "Bác sĩ hiện không nhận lịch khám");
        }

        // Prevent booking into past dates.
        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new BusinessException("INVALID_DATE",
                "Không thể đặt lịch trong quá khứ");
        }

        // Guard against duplicate bookings for the same doctor/date/slot.
        boolean slotTaken = appointmentRepo.existsActiveByDoctorAndSlot(
            doctor.getId(),
            request.getAppointmentDate(),
            request.getTimeSlot());

        if (slotTaken) {
            throw new BusinessException("SLOT_ALREADY_BOOKED",
                "Khung giờ này đã được đặt. Vui lòng chọn khung giờ khác");
        }

        // Persist appointment in initial pending state.
        Appointment appointment = Appointment.builder()
            .appointmentCode(generateAppointmentCode())
            .patient(patient)
            .doctor(doctor)
            .appointmentDate(request.getAppointmentDate())
            .timeSlot(request.getTimeSlot())
            .symptoms(request.getSymptoms())
            .note(request.getNote())
            .consultationFee(doctor.getConsultationFee())
            .status(AppointmentStatus.PENDING)
            .build();
        try {
            appointment = appointmentRepo.save(appointment);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("SLOT_ALREADY_BOOKED",
                    "Khung giờ này đã được đặt. Vui lòng chọn khung giờ khác");
        }
        log.info("Appointment created: {} by patient {} with doctor {}",
            appointment.getAppointmentCode(), patient.getId(), doctor.getId());

        return AppointmentResponse.fromEntity(appointment);
    }

    /**
     * Returns paginated appointments owned by the current patient.
     */
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getCurrentPatientAppointments(Pageable pageable) {
        Long patientId = securityUtils.getCurrentUserId();
        return appointmentRepo.findByPatientId(patientId, pageable)
            .map(AppointmentResponse::fromEntity);
    }

    /**
     * Returns paginated appointments assigned to the current doctor.
     */
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getCurrentDoctorAppointments(
            AppointmentStatus status, Pageable pageable) {
        Long doctorId = securityUtils.getCurrentUserId();
        return appointmentRepo.findByDoctorIdAndStatus(doctorId, status, pageable)
            .map(AppointmentResponse::fromEntity);
    }

    /**
     * Returns a full appointment view including patient, doctor, and optional medical record.
     *
     * <p>Access is restricted to the appointment owner (patient/doctor) or administrators.</p>
     */
    @Transactional(readOnly = true)
    public AppointmentDetailResponse getAppointmentDetail(Long id) {
        Appointment appointment = appointmentRepo.findByIdWithDetails(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy lịch khám"));

        // Enforce role and ownership-based visibility.
        validateViewPermission(appointment);

        // Fetch linked medical record if it exists.
        MedicalRecord record = medicalRecordRepo.findByAppointmentId(id).orElse(null);

        return AppointmentDetailResponse.fromEntity(appointment, record);
    }

    /**
     * Confirms a pending appointment by its assigned doctor.
     *
     * <p>Valid transition is {@code PENDING -> CONFIRMED}.</p>
     */
    @Transactional
    public AppointmentResponse confirmAppointment(Long id) {
        Appointment appointment = appointmentRepo.findByIdWithDetails(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy lịch khám"));

        // Ensure only the assigned doctor can confirm the appointment.
        Long currentDoctorId = securityUtils.getCurrentUserId();
        if (!appointment.getDoctor().getId().equals(currentDoctorId)) {
            throw new BusinessException("FORBIDDEN",
                "Bạn không có quyền xác nhận lịch này");
        }

        // Delegate transition rule enforcement to the domain model.
        appointment.confirm();
        appointment = appointmentRepo.save(appointment);

        log.info("Appointment {} confirmed by doctor {}",
            appointment.getAppointmentCode(), currentDoctorId);

        return AppointmentResponse.fromEntity(appointment);
    }

    /**
     * Cancels an appointment by the requesting patient or doctor.
     *
     * <p>The actor is determined from role context, then ownership and transition
     * constraints are enforced.</p>
     */
    @Transactional
    public AppointmentResponse cancelAppointment(Long id, String reason) {
        Appointment appointment = appointmentRepo.findByIdWithDetails(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy lịch khám"));

        Long currentUserId = securityUtils.getCurrentUserId();
        UserRole role = UserRole.valueOf(securityUtils.getCurrentUserRole());

        // Determine cancellation actor and validate ownership.
        Appointment.CancelledBy cancelledBy;
        if (role == UserRole.PATIENT) {
            if (!appointment.getPatient().getId().equals(currentUserId)) {
                throw new BusinessException("FORBIDDEN",
                    "Bạn không có quyền hủy lịch này");
            }
            cancelledBy = Appointment.CancelledBy.PATIENT;
        } else if (role == UserRole.DOCTOR) {
            if (!appointment.getDoctor().getId().equals(currentUserId)) {
                throw new BusinessException("FORBIDDEN",
                    "Bạn không có quyền hủy lịch này");
            }
            cancelledBy = Appointment.CancelledBy.DOCTOR;
        } else if (role == UserRole.ADMIN) {
            cancelledBy = Appointment.CancelledBy.SYSTEM;
        } else {
            throw new BusinessException("FORBIDDEN",
                "Không có quyền hủy lịch");
        }

        // Delegate cancellation state logic to the domain model.
        appointment.cancel(cancelledBy, reason);
        appointment = appointmentRepo.save(appointment);

        log.info("Appointment {} cancelled by {} (userId={})",
            appointment.getAppointmentCode(), cancelledBy, currentUserId);

        return AppointmentResponse.fromEntity(appointment);
    }

    // -------------------------------- Internal helpers --------------------------------

    /**
     * Generates a human-readable unique appointment code.
     *
     * <p>Format: {@code APT-YYYY-NNNNNN}, for example {@code APT-2024-000125}.</p>
     */
    private String generateAppointmentCode() {
        int year = Year.now().getValue();
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return String.format("APT-%d-%s", year, uuid);
    }

    /**
     * Validates whether the current user can view the provided appointment.
     *
     * <p>Allowed viewers are the appointment patient, appointment doctor, and admins.</p>
     */
    private void validateViewPermission(Appointment appointment) {
        Long currentUserId = securityUtils.getCurrentUserId();
        UserRole role = UserRole.valueOf(securityUtils.getCurrentUserRole());

        if (role == UserRole.ADMIN) {
            return;  // Administrators can access all appointments.
        }

        if (role == UserRole.PATIENT &&
            appointment.getPatient().getId().equals(currentUserId)) {
            return;
        }

        if (role == UserRole.DOCTOR &&
            appointment.getDoctor().getId().equals(currentUserId)) {
            return;
        }

        throw new BusinessException("FORBIDDEN",
            "Bạn không có quyền xem lịch khám này");
    }
}
