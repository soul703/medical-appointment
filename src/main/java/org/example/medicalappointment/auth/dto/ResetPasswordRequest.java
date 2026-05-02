package org.example.medicalappointment.auth.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    @NotBlank
    private String token;

    @NotBlank @Size(min = 8)
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$")
    private String newPassword;

    @NotBlank(message = "Nhập lại mật khẩu không được để trống")
    private String confirmNewPassword;
}
