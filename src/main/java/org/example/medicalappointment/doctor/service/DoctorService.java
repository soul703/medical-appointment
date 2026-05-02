package org.example.medicalappointment.doctor.service;

import org.example.medicalappointment.appointment.enums.TimeSlot;
import org.example.medicalappointment.appointment.repository.AppointmentRepository;
import org.example.medicalappointment.doctor.dto.*;
import org.example.medicalappointment.doctor.entity.Doctor;
import org.example.medicalappointment.doctor.repository.DoctorRepository;
import org.example.medicalappointment.doctor.repository.SpecialtyRepository;
import org.example.medicalappointment.exception.BusinessException;
import org.example.medicalappointment.exception.ResourceNotFoundException;
import org.example.medicalappointment.medical.entity.MedicalRecord;
import org.example.medicalappointment.medical.repository.MedicalRecordRepository;
import org.example.medicalappointment.patient.entity.Patient;
import org.example.medicalappointment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Provides doctor-facing and public doctor directory use cases.
 *
 * <p>Supports searching doctors, retrieving profile details, listing available slots,
 * and loading doctor-owned patient views.</p>
 */
@Service
@RequiredArgsConstructor
public class DoctorService {
    private static final Set<String> ALLOWED_DOCTOR_SORT_FIELDS = Set.of(
        "id", "fullName", "rating", "experienceYears", "consultationFee", "totalReviews"
    );

    private final DoctorRepository doctorRepo;
    private final SpecialtyRepository specialtyRepo;
    private final AppointmentRepository appointmentRepo;
    private final MedicalRecordRepository medicalRecordRepo;
    private final SecurityUtils securityUtils;

    // -------------------------------- Public use cases --------------------------------

    /**
     * Searches doctors with optional specialty filter and name keyword.
     */
    @Transactional(readOnly = true)
    public Page<DoctorResponse> searchDoctors(
            Long specialtyId, String keyword, Long facilityId,
            String region, BigDecimal minPrice, BigDecimal maxPrice,
            Pageable pageable) {
        Pageable safePageable = sanitizeDoctorSearchPageable(pageable);
        String keywordPattern = buildKeywordPattern(keyword);
        return doctorRepo.searchDoctorsAdvanced(
                specialtyId, facilityId, region, minPrice, maxPrice,
                keywordPattern, safePageable)
            .map(DoctorResponse::fromEntity);
    }

    private Pageable sanitizeDoctorSearchPageable(Pageable pageable) {
        Sort safeSort = Sort.unsorted();
        for (Sort.Order order : pageable.getSort()) {
            if (ALLOWED_DOCTOR_SORT_FIELDS.contains(order.getProperty())) {
                safeSort = safeSort.and(Sort.by(order));
            }
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), safeSort);
    }

    private String buildKeywordPattern(String keyword) {
        if (keyword == null) {
            return null;
        }
        String normalizedKeyword = keyword.trim().toLowerCase();
        if (normalizedKeyword.isEmpty()) {
            return null;
        }
        return "%" + normalizedKeyword + "%";
    }

    /**
     * Returns detail information for a single doctor.
     */
    @Transactional(readOnly = true)
    public DoctorDetailResponse getDoctorDetail(Long id) {
        Doctor doctor = doctorRepo.findByIdWithDetails(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy bác sĩ"));
        return DoctorDetailResponse.fromEntity(doctor);
    }

    /**
     * Returns unbooked time slots for the given doctor on a specific date.
     */
    @Transactional(readOnly = true)
    public List<String> getAvailableSlots(Long doctorId, LocalDate date) {
        // Validate doctor existence before resolving slot availability.
        if (!doctorRepo.existsById(doctorId)) {
            throw new ResourceNotFoundException("Không tìm thấy bác sĩ");
        }
        if(date.isBefore(LocalDate.now())) {
            throw new BusinessException("DATE ERROR","Ngày không hợp lệ. Vui lòng chọn ngày hiện tại hoặc tương lai.");
        }
        // Load already-booked slots for exclusion.
        List<TimeSlot> bookedSlots =
            appointmentRepo.findBookedSlotsByDoctorAndDate(doctorId, date);

        // Return remaining selectable slots.
        return Arrays.stream(TimeSlot.values())
            .filter(slot -> !bookedSlots.contains(slot))
            .map(slot -> slot.name() + " (" + slot.getDisplay() + ")")
            .toList();
    }

    /**
     * Returns all available specialties.
     */
    @Transactional(readOnly = true)
    public List<SpecialtyResponse> getAllSpecialties() {
        return specialtyRepo.findAll().stream()
            .map(SpecialtyResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<SpecialtyResponse> getFeaturedSpecialties(int limit) {
        return specialtyRepo.findFeaturedSpecialties(PageRequest.of(0, limit)).stream()
            .map(SpecialtyResponse::fromEntity)
            .toList();
    }

    // ------------------------------ Doctor-owned use cases ------------------------------

    /**
     * Returns profile details of the currently authenticated doctor.
     */
    @Transactional(readOnly = true)
    public DoctorDetailResponse getMyProfile() {
        Long currentUserId = securityUtils.getCurrentUserId();
        Doctor doctor = doctorRepo.findByIdWithDetails(currentUserId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy thông tin bác sĩ"));
        return DoctorDetailResponse.fromEntity(doctor);
    }

    /**
     * Returns patients who have current or historical appointments with the logged-in doctor,
     * enriched with their latest diagnosis from this doctor's medical records.
     */
    @Transactional(readOnly = true)
    public Page<PatientSummaryResponse> getMyPatients(Pageable pageable) {
        Long currentDoctorId = securityUtils.getCurrentUserId();
        Page<Patient> patientPage = appointmentRepo.findPatientsByDoctorId(currentDoctorId, pageable);

        if (patientPage.isEmpty()) {
            return patientPage.map(PatientSummaryResponse::fromEntity);
        }

        List<Long> patientIds = patientPage.getContent().stream()
            .map(Patient::getId)
            .toList();

        Map<Long, MedicalRecord> latestRecordByPatient = medicalRecordRepo
            .findLatestByDoctorAndPatientIds(currentDoctorId, patientIds)
            .stream()
            .collect(Collectors.toMap(
                mr -> mr.getAppointment().getPatient().getId(),
                Function.identity()));

        return patientPage.map(patient -> {
            MedicalRecord latest = latestRecordByPatient.get(patient.getId());
            if (latest != null) {
                return PatientSummaryResponse.fromEntity(
                    patient, latest.getDiagnosis(), latest.getDoctorNote());
            }
            return PatientSummaryResponse.fromEntity(patient);
        });
    }
}
