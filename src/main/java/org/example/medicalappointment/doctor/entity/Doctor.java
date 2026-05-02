package org.example.medicalappointment.doctor.entity;

import org.example.medicalappointment.facility.entity.MedicalFacility;
import org.example.medicalappointment.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Stores doctor profile attributes used for discovery and consultation workflows.
 *
 * <p>Linked one-to-one with {@link User} and many-to-one with {@link Specialty}.</p>
 */
@Entity
@Table(name = "doctors")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Doctor {

    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specialty_id", nullable = false)
    private Specialty specialty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facility_id")
    private MedicalFacility facility;

    @Column(length = 20)
    private String phone;

    @Column(name = "experience_years")
    @Builder.Default
    private Integer experienceYears = 0;

    @Column(columnDefinition = "TEXT")
    private String biography;

    @Column(name = "consultation_fee", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal consultationFee = BigDecimal.ZERO;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "training_process", columnDefinition = "TEXT")
    private String trainingProcess;

    @Column(columnDefinition = "TEXT")
    private String achievements;

    @Column(name = "managed_specialties", columnDefinition = "TEXT")
    private String managedSpecialties;

    @Column(precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(name = "total_reviews")
    @Builder.Default
    private Integer totalReviews = 0;
}
