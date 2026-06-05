package com.wasac.billing.controller;

import com.wasac.billing.dto.auth.ForgotPasswordRequest;
import com.wasac.billing.dto.auth.LoginRequest;
import com.wasac.billing.dto.auth.OtpSendRequest;
import com.wasac.billing.dto.auth.OtpVerifyRequest;
import com.wasac.billing.dto.auth.OtpVerifyResponse;
import com.wasac.billing.dto.auth.RegisterRequest;
import com.wasac.billing.dto.auth.ResendVerificationRequest;
import com.wasac.billing.dto.auth.ResetPasswordRequest;
import com.wasac.billing.dto.common.AuthResponse;
import com.wasac.billing.dto.common.MessageResponse;
import com.wasac.billing.service.AuthService;
import com.wasac.billing.service.OtpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Public authentication endpoints (no JWT required). */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register, login, verify email, reset password, and OTP flows")
@SecurityRequirements
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new user", description = "Creates a disabled account and sends an email verification OTP")
    @ApiResponse(responseCode = "201", description = "Registration accepted")
    public MessageResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/verify")
    @Operation(summary = "Verify email via link token (legacy)", description = "Signup uses OTP — prefer POST /api/auth/otp/verify with EMAIL_VERIFICATION")
    public MessageResponse verify(@RequestParam("token") String token) {
        return authService.verify(token);
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Resend email verification OTP")
    public MessageResponse resendVerification(@Valid @RequestBody ResendVerificationRequest request) {
        return authService.resendVerification(request.email());
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset email")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using token from email or OTP flow")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }

    @PostMapping("/otp/send")
    @Operation(summary = "Send OTP to email")
    public MessageResponse sendOtp(@Valid @RequestBody OtpSendRequest request) {
        return otpService.sendOtp(request);
    }

    @PostMapping("/otp/verify")
    @Operation(summary = "Verify OTP", description = "EMAIL_VERIFICATION enables account; LOGIN returns JWT; PASSWORD_RESET returns reset token")
    public OtpVerifyResponse verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        return otpService.verifyOtp(request);
    }
}
