package org.example.medicalappointment.medical.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SendMedicalRecordEmailRequest {

    @NotBlank(message = "Email người nhận không được để trống")
    @Email(message = "Email không hợp lệ")
    private String recipientEmail;
}
