package com.studentmgmt.repository;

import com.studentmgmt.entity.EmailVerificationToken;
import com.studentmgmt.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {

    Optional<EmailVerificationToken> findByToken(String token);

    @Modifying
    @Query("UPDATE EmailVerificationToken t SET t.verified = true, t.verifiedAt = CURRENT_TIMESTAMP WHERE t.user = :user AND t.verified = false")
    void invalidateAllUserTokens(@Param("user") User user);
}
