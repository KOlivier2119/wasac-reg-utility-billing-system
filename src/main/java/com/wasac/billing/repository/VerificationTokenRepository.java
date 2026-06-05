package com.wasac.billing.repository;

import com.wasac.billing.entity.auth.User;
import com.wasac.billing.entity.auth.VerificationToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findByToken(String token);

    Optional<VerificationToken> findFirstByUserOrderByCreatedAtDesc(User user);
}
