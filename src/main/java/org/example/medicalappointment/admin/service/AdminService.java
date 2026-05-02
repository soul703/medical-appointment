package org.example.medicalappointment.admin.service;

import org.example.medicalappointment.admin.dto.CreateDoctorRequest;
import org.example.medicalappointment.admin.dto.UserListItemResponse;
import org.example.medicalappointment.appointment.dto.AppointmentResponse;
import org.example.medicalappointment.appointment.repository.AppointmentRepository;
import org.example.medicalappointment.doctor.entity.Doctor;
import org.example.medicalappointment.doctor.entity.Specialty;
import org.example.medicalappointment.doctor.repository.DoctorRepository;
import org.example.medicalappointment.doctor.repository.SpecialtyRepository;
import org.example.medicalappointment.exception.BusinessException;
import org.example.medicalappointment.exception.ResourceNotFoundException;
import org.example.medicalappointment.patient.entity.Patient;
import org.example.medicalappointment.patient.repository.PatientRepository;
import org.example.medicalappointment.user.entity.User;
import org.example.medicalappointment.user.enums.UserRole;
import org.example.medicalappointment.user.enums.UserStatus;
import org.example.medicalappointment.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer handling all administrative operations.
 *
 * <p>Responsible for doctor account provisioning, user account
 * status management (lock/unlock), and user listing with filtering.</p>
 *
 * @see AdminController
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepo;
    private final DoctorRepository doctorRepo;
    private final PatientRepository patientRepo;
    private final SpecialtyRepository specialtyRepo;
    private final AppointmentRepository appointmentRepo;
    private final PasswordEncoder passwordEncoder;

    /**
     * Provisions a new doctor account by creating both {@link User} credentials
     * and a {@link Doctor} profile in a single transaction.
     *
     * @param request the doctor creation payload
     * @return the newly created user ID
     * @throws BusinessException           if the email is already registered
     * @throws ResourceNotFoundException   if the specified specialty does not exist
     */
    @Transactional
    public Long createDoctor(CreateDoctorRequest request) {
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new BusinessException("EMAIL_ALREADY_EXISTS",
                "Email đã tồn tại");
        }

        Specialty specialty = specialtyRepo.findById(request.getSpecialtyId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy chuyên khoa"));

        User user = User.builder()
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(UserRole.DOCTOR)
            .status(UserStatus.ACTIVE)
            .build();
        user = userRepo.save(user);

        Doctor doctor = Doctor.builder()
            .user(user)
            .fullName(request.getFullName())
            .specialty(specialty)
            .phone(request.getPhone())
            .experienceYears(request.getExperienceYears() != null ?
                request.getExperienceYears() : 0)
            .biography(request.getBiography())
            .consultationFee(request.getConsultationFee())
            .avatarUrl(request.getAvatarUrl())
            .trainingProcess(request.getTrainingProcess())
            .achievements(request.getAchievements())
            .managedSpecialties(request.getManagedSpecialties())
            .build();
        doctorRepo.save(doctor);

        log.info("Admin created doctor account: {} - {}",
            user.getEmail(), request.getFullName());

        return user.getId();
    }

    /**
     * Locks a user account, preventing login and system access.
     * Applicable to {@code PATIENT} and {@code DOCTOR} roles only; admin accounts cannot be locked.
     *
     * @param userId the target user ID
     * @throws ResourceNotFoundException if the user does not exist
     * @throws BusinessException         if the target is an admin or is already locked
     */
    @Transactional
    public void lockUser(Long userId, String reason) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy user"));

        if (user.getRole() == UserRole.ADMIN) {
            throw new BusinessException("CANNOT_LOCK_ADMIN",
                "Không thể khóa tài khoản admin");
        }

        if (user.isLocked()) {
            throw new BusinessException("ALREADY_LOCKED",
                "Tài khoản đã bị khóa");
        }

        user.lock(reason);
        userRepo.save(user);

        log.info("Admin locked user: {} (role={}, reason={})",
            user.getEmail(), user.getRole(), reason);
    }

    /**
     * Unlocks a previously locked user account, restoring system access.
     *
     * @param userId the target user ID
     * @throws ResourceNotFoundException if the user does not exist
     * @throws BusinessException         if the account is already active
     */
    @Transactional
    public void unlockUser(Long userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Không tìm thấy user"));

        if (user.isActive()) {
            throw new BusinessException("ALREADY_ACTIVE",
                "Tài khoản đang active");
        }

        user.unlock();
        userRepo.save(user);

        log.info("Admin unlocked user: {} (role={})",
            user.getEmail(), user.getRole());
    }

    /**
     * Retrieves a paginated list of all users with optional role and status filters.
     *
     * @param role     optional role filter; {@code null} returns all roles
     * @param status   optional status filter; {@code null} returns all statuses
     * @param pageable pagination and sorting parameters
     * @return a page of {@link UserListItemResponse} projections
     */
    @Transactional(readOnly = true)
    public Page<UserListItemResponse> getAllUsers(
            UserRole role, UserStatus status, Pageable pageable) {
        String roleStr = role != null ? role.name() : null;
        String statusStr = status != null ? status.name() : null;
        return userRepo.findAllFilteredWithNames(roleStr, statusStr, pageable)
            .map(this::toUserListItem);
    }

    /**
     * Returns paginated appointments for a specific patient (admin view).
     */
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getAppointmentsByPatientId(Long patientId, Pageable pageable) {
        if (!patientRepo.existsById(patientId)) {
            throw new ResourceNotFoundException("Không tìm thấy bệnh nhân");
        }
        return appointmentRepo.findByPatientId(patientId, pageable)
            .map(AppointmentResponse::fromEntity);
    }

    /**
     * Returns paginated appointments for a specific doctor (admin view).
     */
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getAppointmentsByDoctorId(Long doctorId, Pageable pageable) {
        if (!doctorRepo.existsById(doctorId)) {
            throw new ResourceNotFoundException("Không tìm thấy bác sĩ");
        }
        return appointmentRepo.findByDoctorIdAndStatus(doctorId, null, pageable)
            .map(AppointmentResponse::fromEntity);
    }

    private UserListItemResponse toUserListItem(Object[] row) {
        return UserListItemResponse.builder()
            .id(((Number) row[0]).longValue())
            .email((String) row[1])
            .role((String) row[2])
            .status((String) row[3])
            .createdAt(row[4] != null ? ((java.sql.Timestamp) row[4]).toLocalDateTime() : null)
            .fullName((String) row[5])
            .lockReason((String) row[6])
            .lockedAt(row[7] != null ? ((java.sql.Timestamp) row[7]).toLocalDateTime() : null)
            .build();
    }
}
