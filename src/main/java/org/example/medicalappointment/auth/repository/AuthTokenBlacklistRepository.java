package org.example.medicalappointment.auth.repository;

import org.example.medicalappointment.auth.entity.AuthTokenBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AuthTokenBlacklistRepository extends JpaRepository<AuthTokenBlacklist, Long> {

    boolean existsByTokenHashAndExpiresAtAfter(String tokenHash, LocalDateTime now);

    long deleteByExpiresAtBefore(LocalDateTime now);
}
