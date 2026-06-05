package com.wasac.billing.service;

import com.wasac.billing.entity.auth.OtpCode;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.OtpPurpose;
import com.wasac.billing.exception.InvalidOtpException;
import com.wasac.billing.exception.VerificationException;
import com.wasac.billing.repository.OtpCodeRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.service.mail.MailService;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Issues and emails OTP codes (no dependency on AuthService). */
@Service
@RequiredArgsConstructor
@Slf4j
public class OtpDeliveryService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final OtpCodeRepository otpCodeRepository;
    private final UserRepository userRepository;
    private final MailService mailService;

    @Value("${app.otp.expiration-minutes}")
    private long otpExpirationMinutes;

    @Value("${app.otp.length}")
    private int otpLength;

    @Transactional
    public void sendOtp(String rawEmail, OtpPurpose purpose) {
        String email = rawEmail.trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new VerificationException("No account found for that email"));

        validatePurposeForUser(user, purpose);

        otpCodeRepository
                .findFirstByEmailAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(email, purpose)
                .filter(otp -> !otp.isExpired())
                .ifPresent(otp -> {
                    throw new InvalidOtpException(
                            "An active OTP already exists. Please wait for it to expire or use the code sent.");
                });

        String code = generateOtpCode();
        OtpCode otpCode = OtpCode.builder()
                .email(email)
                .code(code)
                .purpose(purpose)
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpirationMinutes))
                .build();
        otpCodeRepository.save(otpCode);

        mailService.sendOtpEmail(
                user.getEmail(), user.getFirstName(), code, purpose, otpExpirationMinutes);

        log.info("OTP sent to {} for purpose {}", email, purpose);
    }

    private void validatePurposeForUser(User user, OtpPurpose purpose) {
        if (purpose == OtpPurpose.EMAIL_VERIFICATION && user.isEnabled()) {
            throw new VerificationException("This account is already verified");
        }
        if (purpose == OtpPurpose.LOGIN && !user.isEnabled()) {
            throw new VerificationException("Account not verified. Please verify your email first.");
        }
    }

    private String generateOtpCode() {
        int bound = (int) Math.pow(10, otpLength);
        int min = bound / 10;
        int code = RANDOM.nextInt(bound - min) + min;
        return String.format("%0" + otpLength + "d", code);
    }
}
