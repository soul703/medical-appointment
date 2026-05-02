package org.example.medicalappointment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI medicalAppOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Medical Appointment API")
                        .description("API documentation for Medical Appointment Booking System")
                        .version("v1.0.0"));
    }
}
