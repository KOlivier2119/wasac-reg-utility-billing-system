package com.wasac.billing.repository;

import com.wasac.billing.entity.auth.PasswordResetToken;
import com.wasac.billing.entity.auth.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUserAndUsedAtIsNull(User user);
}
