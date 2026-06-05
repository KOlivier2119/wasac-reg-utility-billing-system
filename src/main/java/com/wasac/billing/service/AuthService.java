package com.wasac.billing.service;

import com.wasac.billing.dto.auth.ForgotPasswordRequest;
import com.wasac.billing.dto.auth.LoginRequest;
import com.wasac.billing.dto.auth.RegisterRequest;
import com.wasac.billing.dto.auth.ResetPasswordRequest;
import com.wasac.billing.dto.common.AuthResponse;
import com.wasac.billing.dto.common.MessageResponse;
import com.wasac.billing.entity.auth.PasswordResetToken;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.entity.auth.VerificationToken;
import com.wasac.billing.enums.OtpPurpose;
import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.exception.EmailAlreadyUsedException;
import com.wasac.billing.exception.NationalIdAlreadyUsedException;
import com.wasac.billing.exception.TokenExpiredException;
import com.wasac.billing.exception.VerificationException;
import com.wasac.billing.repository.PasswordResetTokenRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.repository.VerificationTokenRepository;
import com.wasac.billing.security.JwtService;
import com.wasac.billing.service.mail.MailService;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private static final String FORGOT_PASSWORD_MESSAGE =
            "If an account exists for that email, a password reset link has been sent.";

    private static final String REGISTER_OTP_MESSAGE =
            "Registration successful. Enter the verification code sent to your email, then sign in.";

    private static final String RESEND_OTP_MESSAGE =
            "A new verification code has been sent to your email.";

    private final UserRepository userRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final MailService mailService;
    private final OtpDeliveryService otpDeliveryService;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.password-reset.expiration-minutes}")
    private long passwordResetExpirationMinutes;

    @Transactional
    public MessageResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }

        String nationalId = request.nationalId().trim();
        if (userRepository.existsByNationalId(nationalId)) {
            throw new NationalIdAlreadyUsedException(nationalId);
        }

        User user = User.builder()
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .email(email)
                .nationalId(nationalId)
                .phoneNumber(request.phoneNumber() != null ? request.phoneNumber().trim() : null)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.CUSTOMER)
                .status(UserStatus.INACTIVE)
                .build();
        userRepository.save(user);

        otpDeliveryService.sendOtp(email, OtpPurpose.EMAIL_VERIFICATION);

        log.info("Registered new user {} (pending OTP verification)", email);
        return new MessageResponse(REGISTER_OTP_MESSAGE);
    }

    /**
     * Legacy link-based verification. Signup now uses OTP via
     * {@code POST /api/auth/otp/verify} with purpose {@code EMAIL_VERIFICATION}.
     */
    @Transactional
    public MessageResponse verify(String token) {
        VerificationToken verificationToken = verificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new VerificationException("Invalid verification token"));

        if (verificationToken.isConfirmed()) {
            throw new VerificationException("This verification link has already been used");
        }
        if (verificationToken.isExpired()) {
            throw new VerificationException("This verification link has expired. Please request a new one.");
        }

        User user = verificationToken.getUser();
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        verificationToken.setConfirmedAt(LocalDateTime.now());
        verificationTokenRepository.save(verificationToken);

        mailService.sendWelcomeEmail(user.getEmail(), user.getFirstName());

        log.info("Verified email for user {} via link", user.getEmail());
        return new MessageResponse("Email verified successfully. You can now log in.");
    }

    @Transactional
    public MessageResponse resendVerification(String rawEmail) {
        String email = rawEmail.trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new VerificationException("No account found for that email"));

        if (user.getStatus() == UserStatus.ACTIVE) {
            throw new VerificationException("This account is already verified");
        }

        otpDeliveryService.sendOtp(email, OtpPurpose.EMAIL_VERIFICATION);
        return new MessageResponse(RESEND_OTP_MESSAGE);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        return buildAuthResponse(email);
    }

    public AuthResponse buildAuthResponse(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found: " + email));

        String token = jwtService.generateToken(Map.of("role", user.getRole().name()), user);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                user.getEmail(),
                user.getRole());
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.email().trim().toLowerCase();
        userRepository.findByEmail(email).ifPresent(this::sendPasswordResetToken);
        return new MessageResponse(FORGOT_PASSWORD_MESSAGE);
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new TokenExpiredException("Invalid or expired reset token"));

        if (resetToken.isUsed()) {
            throw new TokenExpiredException("This reset link has already been used");
        }
        if (resetToken.isExpired()) {
            throw new TokenExpiredException("This reset link has expired. Please request a new one.");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        resetToken.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(resetToken);

        log.info("Password reset for user {}", user.getEmail());
        return new MessageResponse("Password has been reset successfully. You can now log in.");
    }

    @Transactional
    public void sendPasswordResetToken(User user) {
        String token = createPasswordResetToken(user);
        String resetUrl = baseUrl + "/api/auth/reset-password?token=" + token;
        mailService.sendPasswordResetEmail(
                user.getEmail(), user.getFirstName(), resetUrl, passwordResetExpirationMinutes);
    }

    /** Creates a reset token without sending email (e.g. after OTP verification). */
    @Transactional
    public String createPasswordResetToken(User user) {
        passwordResetTokenRepository.deleteByUserAndUsedAtIsNull(user);

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(passwordResetExpirationMinutes))
                .build();
        passwordResetTokenRepository.save(resetToken);
        return token;
    }
}
