package org.example.medicalappointment.user.entity;

import org.example.medicalappointment.user.enums.UserRole;
import org.example.medicalappointment.user.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Core account entity shared by patient, doctor, and admin personas.
 *
 * <p>Represents authentication identity with role and lifecycle status controls.</p>
 */
@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique login identifier used as username. */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /** BCrypt-hashed password (plain text is never persisted). */
    @Column(nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "lock_reason", length = 500)
    private String lockReason;

    @Column(name = "locked_at")
    private LocalDateTime lockedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // -------------------------------- Domain helpers --------------------------------

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public boolean isLocked() {
        return status == UserStatus.LOCKED;
    }

    public void lock(String reason) {
        this.status = UserStatus.LOCKED;
        this.lockReason = reason;
        this.lockedAt = LocalDateTime.now();
    }

    public void unlock() {
        this.status = UserStatus.ACTIVE;
        this.lockReason = null;
        this.lockedAt = null;
    }
}
