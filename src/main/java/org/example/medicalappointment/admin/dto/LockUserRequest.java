package org.example.medicalappointment.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LockUserRequest {

    @NotBlank(message = "Lý do khóa tài khoản không được để trống")
    @Size(max = 500, message = "Lý do khóa tối đa 500 ký tự")
    private String reason;
}
