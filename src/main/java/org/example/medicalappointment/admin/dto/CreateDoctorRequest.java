package org.example.medicalappointment.admin.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateDoctorRequest {

    @NotBlank @Email @Size(max = 100)
    private String email;

    @NotBlank @Size(min = 8)
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$")
    private String password;

    @NotBlank @Size(max = 100)
    private String fullName;

    @NotNull(message = "Vui lòng chọn chuyên khoa")
    private Long specialtyId;

    @Pattern(regexp = "^(0|\\+84)[0-9]{9,10}$")
    private String phone;

    @Min(value = 0, message = "Số năm kinh nghiệm không được âm")
    @Max(value = 70)
    private Integer experienceYears;

    @Size(max = 2000)
    private String biography;

    @DecimalMin(value = "0.0", message = "Phí khám không được âm")
    private BigDecimal consultationFee;

    @Size(max = 500)
    private String avatarUrl;

    private String trainingProcess;

    private String achievements;

    private String managedSpecialties;
}
