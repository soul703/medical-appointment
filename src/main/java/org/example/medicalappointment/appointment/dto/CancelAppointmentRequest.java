package org.example.medicalappointment.appointment.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CancelAppointmentRequest {
    @NotBlank(message = "Vui lòng nhập lý do hủy")
    @Size(max = 500)
    private String reason;
}
