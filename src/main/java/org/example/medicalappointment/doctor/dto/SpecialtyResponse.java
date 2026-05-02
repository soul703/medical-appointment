package org.example.medicalappointment.doctor.dto;

import org.example.medicalappointment.doctor.entity.Specialty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SpecialtyResponse {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;

    public static SpecialtyResponse fromEntity(Specialty specialty) {
        if (specialty == null) return null;
        return SpecialtyResponse.builder()
            .id(specialty.getId())
            .name(specialty.getName())
            .description(specialty.getDescription())
            .iconUrl(specialty.getIconUrl())
            .build();
    }
}
