package org.example.medicalappointment.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.example.medicalappointment.patient.enums.Gender;

import java.time.LocalDate;

@Data
public class CreatePatientRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String fullName;

    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
}
