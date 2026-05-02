package org.example.medicalappointment.medical.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateMedicalRecordRequest {

    @NotNull(message = "Vui lòng chọn lịch khám")
    private Long appointmentId;

    @NotBlank(message = "Vui lòng nhập chẩn đoán")
    @Size(max = 5000)
    private String diagnosis;

    @Size(max = 5000)
    private String prescription;

    @Size(max = 2000)
    private String doctorNote;

    @FutureOrPresent(message = "Ngày tái khám không được trong quá khứ")
    private LocalDate followUpDate;
}
