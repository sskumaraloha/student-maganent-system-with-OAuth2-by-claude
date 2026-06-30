package com.studentmgmt.repository;

import com.studentmgmt.entity.PasswordResetToken;
import com.studentmgmt.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByToken(String token);

    @Modifying
    @Query("UPDATE PasswordResetToken t SET t.used = true, t.usedAt = CURRENT_TIMESTAMP WHERE t.user = :user AND t.used = false")
    void invalidateAllUserTokens(@Param("user") User user);
}
