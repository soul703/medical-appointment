package org.example.medicalappointment.auth.service;

import org.example.medicalappointment.auth.dto.*;
import org.example.medicalappointment.auth.entity.AuthTokenBlacklist;
import org.example.medicalappointment.auth.entity.PasswordReset;
import org.example.medicalappointment.auth.repository.AuthTokenBlacklistRepository;
import org.example.medicalappointment.auth.repository.PasswordResetRepository;
import org.example.medicalappointment.doctor.entity.Doctor;
import org.example.medicalappointment.doctor.repository.DoctorRepository;
import org.example.medicalappointment.exception.BusinessException;
import org.example.medicalappointment.patient.entity.Patient;
import org.example.medicalappointment.patient.repository.PatientRepository;
import org.example.medicalappointment.security.JwtService;
import org.example.medicalappointment.security.TokenHashService;
import org.example.medicalappointment.user.entity.User;
import org.example.medicalappointment.user.enums.UserRole;
import org.example.medicalappointment.user.enums.UserStatus;
import org.example.medicalappointment.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Orchestrates authentication and credential recovery workflows.
 *
 * <p>Includes patient self-registration, login, forgot-password, and password reset.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepo;
    private final PatientRepository patientRepo;
    private final DoctorRepository doctorRepo;
    private final PasswordResetRepository resetRepo;
    private final AuthTokenBlacklistRepository tokenBlacklistRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenHashService tokenHashService;
    private final Environment environment;

    /**
     * Registers a new patient account by creating both credential and profile records.
     */
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("PASSWORD_MISMATCH",
                "Mật khẩu nhập lại không khớp");
        }

        // Ensure email uniqueness before creating account records.
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new BusinessException("EMAIL_ALREADY_EXISTS",
                "Email đã được đăng ký");
        }

        // Persist authentication account with encoded password and patient role.
        User user = User.builder()
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(UserRole.PATIENT)
            .status(UserStatus.ACTIVE)
            .build();
        user = userRepo.save(user);

        // Persist patient profile linked to the user account.
        Patient patient = Patient.builder()
            .user(user)
            .fullName(request.getFullName())
            .phone(request.getPhone())
            .dateOfBirth(request.getDateOfBirth())
            .gender(request.getGender())
            .address(request.getAddress())
            .build();
        patientRepo.save(patient);

        log.info("New patient registered: {}", user.getEmail());

        return RegisterResponse.builder()
            .userId(user.getId())
            .email(user.getEmail())
            .role(user.getRole().name())
            .build();
    }

    /**
     * Authenticates a user and returns a JWT plus caller-facing profile metadata.
     */
    public LoginResponse login(LoginRequest request) {
        // Resolve user account by email.
        User user = userRepo.findByEmail(request.getEmail())
            .orElseThrow(() -> new BusinessException("INVALID_CREDENTIALS",
                "Email hoặc mật khẩu không đúng"));

        // Reject login when the account is administratively locked.
        if (user.isLocked()) {
            throw new BusinessException("ACCOUNT_LOCKED",
                "Tài khoản đã bị khóa. Vui lòng liên hệ admin");
        }

        // Verify submitted password against stored hash.
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("INVALID_CREDENTIALS",
                "Email hoặc mật khẩu không đúng");
        }

        // Issue signed JWT for stateless authentication.
        String token = jwtService.generateToken(user);

        // Resolve display name from role-specific profile source.
        String fullName = resolveFullName(user);

        log.info("User logged in: {} ({})", user.getEmail(), user.getRole());

        return LoginResponse.builder()
            .token(token)
            .tokenType("Bearer")
            .expiresIn(jwtService.getExpirationSeconds())
            .userId(user.getId())
            .email(user.getEmail())
            .role(user.getRole().name())
            .fullName(fullName)
            .build();
    }

    /**
     * Creates a one-time password reset token and stores it with expiration metadata.
     *
     * <p>In production environments, the token should be delivered via email channel.</p>
     */
    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepo.findByEmail(request.getEmail())
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND",
                "Email không tồn tại trong hệ thống"));

        // Generate a unique token for the reset flow.
        String token = UUID.randomUUID().toString();

        PasswordReset reset = PasswordReset.builder()
            .user(user)
            .token(token)
            .expiresAt(LocalDateTime.now().plusHours(1))
            .used(false)
            .build();
        resetRepo.save(reset);

        // emailService.sendPasswordResetEmail(user.getEmail(), token);

        log.info("Password reset requested for: {}", user.getEmail());

        ForgotPasswordResponse.ForgotPasswordResponseBuilder responseBuilder =
            ForgotPasswordResponse.builder()
                .email(user.getEmail())
                .expiresAt(reset.getExpiresAt());

        boolean isDevProfile = environment.matchesProfiles("dev");
        if (isDevProfile) {
            responseBuilder.token(token);
        }

        return responseBuilder.build();
    }

    /**
     * Resets account password using a valid, unexpired, unused reset token.
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new BusinessException("PASSWORD_MISMATCH",
                "Mật khẩu nhập lại không khớp");
        }

        PasswordReset reset = resetRepo.findByToken(request.getToken())
            .orElseThrow(() -> new BusinessException("INVALID_TOKEN",
                "Token không hợp lệ"));

        if (!reset.isValid()) {
            throw new BusinessException("TOKEN_EXPIRED",
                "Token đã hết hạn hoặc đã được sử dụng");
        }

        // Update account password with a new encoded hash.
        User user = reset.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepo.save(user);

        // Mark reset token as consumed to prevent replay.
        reset.markUsed();
        resetRepo.save(reset);

        log.info("Password reset successful for: {}", user.getEmail());
    }

    @Transactional
    public void logout(String authorizationHeader) {
        String token = extractBearerToken(authorizationHeader);
        if (!jwtService.isValid(token)) {
            throw new BusinessException("INVALID_TOKEN", "Token không hợp lệ hoặc đã hết hạn");
        }

        String tokenHash = tokenHashService.sha256(token);
        if (tokenBlacklistRepo.existsByTokenHashAndExpiresAtAfter(tokenHash, LocalDateTime.now())) {
            log.info("Logout skipped: token already revoked (hash={})", tokenHash.substring(0, 12));
            return;
        }

        AuthTokenBlacklist blacklistedToken = AuthTokenBlacklist.builder()
            .tokenHash(tokenHash)
            .userId(jwtService.extractUserId(token))
            .expiresAt(jwtService.extractExpiration(token))
            .build();
        try {
            tokenBlacklistRepo.save(blacklistedToken);
        } catch (DataIntegrityViolationException ex) {
            log.info("Logout skipped after concurrent revoke (hash={})", tokenHash.substring(0, 12));
            return;
        }

        log.info("Token revoked successfully (userId={}, hash={})",
            blacklistedToken.getUserId(), tokenHash.substring(0, 12));
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new BusinessException("INVALID_TOKEN", "Authorization header không hợp lệ");
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) {
            throw new BusinessException("INVALID_TOKEN", "Authorization header không hợp lệ");
        }
        return token;
    }

    /** Resolve full name based on user role */
    private String resolveFullName(User user) {
        return switch (user.getRole()) {
            case PATIENT -> patientRepo.findById(user.getId())
                .map(Patient::getFullName).orElse(user.getEmail());
            case DOCTOR -> doctorRepo.findById(user.getId())
                .map(Doctor::getFullName).orElse(user.getEmail());
            case ADMIN -> "Administrator";
        };
    }
}
