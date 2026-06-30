package com.studentmgmt.scheduler;

import com.studentmgmt.repository.EmailVerificationTokenRepository;
import com.studentmgmt.repository.PasswordResetTokenRepository;
import com.studentmgmt.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;

    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Starting expired token cleanup...");

        long deletedRefreshTokens = deleteExpiredRefreshTokens();
        long deletedPasswordTokens = deleteExpiredPasswordResetTokens();
        long deletedEmailTokens = deleteExpiredEmailVerificationTokens();

        log.info("Token cleanup completed. Deleted: {} refresh tokens, {} password reset tokens, {} email verification tokens",
                deletedRefreshTokens, deletedPasswordTokens, deletedEmailTokens);
    }

    private long deleteExpiredRefreshTokens() {
        var expiredTokens = refreshTokenRepository.findAll(PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(t -> t.isExpired() || t.isRevoked())
                .toList();
        refreshTokenRepository.deleteAll(expiredTokens);
        return expiredTokens.size();
    }

    private long deleteExpiredPasswordResetTokens() {
        var expiredTokens = passwordResetTokenRepository.findAll(PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(t -> t.isExpired() || t.isUsed())
                .toList();
        passwordResetTokenRepository.deleteAll(expiredTokens);
        return expiredTokens.size();
    }

    private long deleteExpiredEmailVerificationTokens() {
        var expiredTokens = emailVerificationTokenRepository.findAll(PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(t -> t.isExpired() || t.isVerified())
                .toList();
        emailVerificationTokenRepository.deleteAll(expiredTokens);
        return expiredTokens.size();
    }
}
