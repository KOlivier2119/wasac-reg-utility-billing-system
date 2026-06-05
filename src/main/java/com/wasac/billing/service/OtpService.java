package com.wasac.billing.service;

import com.wasac.billing.dto.auth.OtpSendRequest;
import com.wasac.billing.dto.auth.OtpVerifyRequest;
import com.wasac.billing.dto.auth.OtpVerifyResponse;
import com.wasac.billing.dto.common.MessageResponse;
import com.wasac.billing.entity.auth.OtpCode;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.OtpPurpose;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.exception.InvalidOtpException;
import com.wasac.billing.exception.VerificationException;
import com.wasac.billing.repository.OtpCodeRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.service.mail.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private static final int MAX_ATTEMPTS = 5;

    private final OtpCodeRepository otpCodeRepository;
    private final UserRepository userRepository;
    private final MailService mailService;
    private final AuthService authService;
    private final OtpDeliveryService otpDeliveryService;
    private final CustomerService customerService;

    public MessageResponse sendOtp(OtpSendRequest request) {
        otpDeliveryService.sendOtp(request.email(), request.purpose());
        return new MessageResponse("A one-time code has been sent to your email.");
    }

    @Transactional
    public OtpVerifyResponse verifyOtp(OtpVerifyRequest request) {
        String email = request.email().trim().toLowerCase();
        String code = request.code().trim();
        OtpPurpose purpose = request.purpose();

        OtpCode otp = otpCodeRepository
                .findFirstByEmailAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(email, purpose)
                .orElseThrow(() -> new InvalidOtpException("No active OTP found for this email and purpose"));

        if (otp.isConsumed()) {
            throw new InvalidOtpException("This OTP has already been used");
        }
        if (otp.isExpired()) {
            throw new InvalidOtpException("This OTP has expired. Please request a new one.");
        }
        if (otp.getAttempts() >= MAX_ATTEMPTS) {
            throw new InvalidOtpException("Too many failed attempts. Please request a new OTP.");
        }

        if (!otp.getCode().equals(code)) {
            otp.setAttempts(otp.getAttempts() + 1);
            otpCodeRepository.save(otp);
            throw new InvalidOtpException("Invalid OTP code");
        }

        otp.setConsumedAt(java.time.LocalDateTime.now());
        otpCodeRepository.save(otp);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new VerificationException("No account found for that email"));

        return switch (purpose) {
            case LOGIN -> {
                if (!user.isEnabled()) {
                    throw new VerificationException("Account not verified. Please verify your email first.");
                }
                yield OtpVerifyResponse.login(authService.buildAuthResponse(email));
            }
            case PASSWORD_RESET -> {
                String resetToken = authService.createPasswordResetToken(user);
                yield OtpVerifyResponse.passwordReset(resetToken);
            }
            case EMAIL_VERIFICATION -> {
                user.setStatus(UserStatus.ACTIVE);
                userRepository.save(user);
                customerService.ensureCustomerProfileForUser(user);
                mailService.sendWelcomeEmail(user.getEmail(), user.getFirstName());
                yield OtpVerifyResponse.message("Email verified successfully. You can now log in.");
            }
        };
    }
}
