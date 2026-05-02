package org.example.medicalappointment.auth.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ForgotPasswordResponse {
    private String email;
    private String token;
    private LocalDateTime expiresAt;
}
