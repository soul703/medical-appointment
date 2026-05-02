package org.example.medicalappointment.facility.dto;

import org.example.medicalappointment.facility.entity.MedicalFacility;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MedicalFacilityResponse {
    private Long id;
    private String name;
    private String address;
    private String region;
    private String workingHours;
    private String importantNotes;
    private BigDecimal baseCost;
    private String description;
    private String imageUrl;

    public static MedicalFacilityResponse fromEntity(MedicalFacility facility) {
        return MedicalFacilityResponse.builder()
            .id(facility.getId())
            .name(facility.getName())
            .address(facility.getAddress())
            .region(facility.getRegion())
            .workingHours(facility.getWorkingHours())
            .importantNotes(facility.getImportantNotes())
            .baseCost(facility.getBaseCost())
            .description(facility.getDescription())
            .imageUrl(facility.getImageUrl())
            .build();
    }
}
