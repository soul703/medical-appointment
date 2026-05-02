package org.example.medicalappointment.patient.dto;

import org.example.medicalappointment.patient.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdatePatientRequest {

    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String fullName;

    @Pattern(regexp = "^(0|\\+84)[0-9]{9,10}$",
             message = "Số điện thoại không hợp lệ")
    private String phone;

    @Past(message = "Ngày sinh phải trong quá khứ")
    private LocalDate dateOfBirth;

    private Gender gender;

    @Size(max = 500)
    private String address;

    @Size(max = 500)
    private String avatarUrl;
}
