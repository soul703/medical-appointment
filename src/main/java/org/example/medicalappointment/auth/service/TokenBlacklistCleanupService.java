package org.example.medicalappointment.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.medicalappointment.auth.repository.AuthTokenBlacklistRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenBlacklistCleanupService {

    private final AuthTokenBlacklistRepository tokenBlacklistRepo;

    @Scheduled(cron = "${security.token-blacklist.cleanup-cron:0 0 * * * *}")
    @Transactional
    public void cleanupExpiredTokens() {
        long deleted = tokenBlacklistRepo.deleteByExpiresAtBefore(LocalDateTime.now());
        if (deleted > 0) {
            log.info("Token blacklist cleanup removed {} expired record(s)", deleted);
        }
    }
}
