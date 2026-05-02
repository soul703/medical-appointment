package org.example.medicalappointment.auth.entity;

import org.example.medicalappointment.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * One-time password reset token persisted for credential recovery flow.
 *
 * <p>Each token is time-bound and can only be consumed once.</p>
 */
@Entity
@Table(name = "password_resets")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PasswordReset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, unique = true, length = 100)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Builder.Default
    private Boolean used = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /** Returns whether token is unused and not expired at evaluation time. */
    public boolean isValid() {
        return !used && LocalDateTime.now().isBefore(expiresAt);
    }

    /** Marks token as consumed to prevent reuse. */
    public void markUsed() {
        this.used = true;
    }
}
