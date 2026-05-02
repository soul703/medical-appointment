package org.example.medicalappointment.appointment.dto;

import org.example.medicalappointment.appointment.enums.TimeSlot;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateAppointmentRequest {

    @NotNull(message = "Vui lòng chọn bác sĩ")
    private Long doctorId;

    @NotNull(message = "Vui lòng chọn ngày khám")
    @FutureOrPresent(message = "Ngày khám không được trong quá khứ")
    private LocalDate appointmentDate;

    @NotNull(message = "Vui lòng chọn khung giờ")
    private TimeSlot timeSlot;

    @NotBlank(message = "Vui lòng mô tả triệu chứng")
    @Size(max = 2000, message = "Triệu chứng tối đa 2000 ký tự")
    private String symptoms;

    @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
    private String note;
}
