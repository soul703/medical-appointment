package org.example.medicalappointment.auth.controller;

import org.example.medicalappointment.auth.dto.*;
import org.example.medicalappointment.auth.service.AuthService;
import org.example.medicalappointment.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Public authentication endpoints for registration, login, and password recovery.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** Registers a new patient account. */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(
                "REGISTER_SUCCESS",
                "Đăng ký thành công",
                response));
    }

    /** Authenticates a user and returns an access token with profile context. */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(
            "LOGIN_SUCCESS",
            "Đăng nhập thành công",
            response));
    }

    /** Starts password reset flow by issuing a reset token for the provided email. */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<ForgotPasswordResponse>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        ForgotPasswordResponse response = authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.success(
            "RESET_TOKEN_SENT",
            "Token đặt lại mật khẩu đã được gửi đến email",
            response));
    }

    /** Completes password reset using a valid reset token and new password. */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success(
            "PASSWORD_RESET",
                "Đặt lại mật khẩu thành công. Vui lòng đăng nhập lại",
                null));
    }

    /** Revokes current access token and ends caller session. */
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        authService.logout(authorizationHeader);
        return ResponseEntity.ok(ApiResponse.success(
            "LOGOUT_SUCCESS",
            "Đăng xuất thành công",
            null));
    }
}
