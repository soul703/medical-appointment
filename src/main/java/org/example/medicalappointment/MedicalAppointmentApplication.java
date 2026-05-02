package org.example.medicalappointment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MedicalAppointmentApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicalAppointmentApplication.class, args);
    }

}
