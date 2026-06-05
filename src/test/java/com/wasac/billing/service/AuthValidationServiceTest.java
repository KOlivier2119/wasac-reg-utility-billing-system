package com.wasac.billing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wasac.billing.dto.auth.RegisterRequest;
import com.wasac.billing.dto.auth.ResetPasswordRequest;
import com.wasac.billing.dto.user.CreateUserRequest;
import com.wasac.billing.entity.auth.PasswordResetToken;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.exception.TokenExpiredException;
import com.wasac.billing.repository.PasswordResetTokenRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.validation.PasswordPolicy;
import com.wasac.billing.validation.InputValidationPolicy;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthValidationServiceTest {

    @Autowired
    private Validator validator;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User resetUser;

    @BeforeEach
    void setUp() {
        resetUser = userRepository.save(User.builder()
                .firstName("Reset")
                .lastName("User")
                .email("reset.validation@wasac.local")
                .nationalId("1900000000000001")
                .password(passwordEncoder.encode("StrongPass1!"))
                .role(Role.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build());
    }

    @Test
    void passwordPolicyRegex_enforcesOwaspBasicRule() {
        assertThat("StrongPass1!").matches(PasswordPolicy.OWASP_BASIC_REGEX);
        assertThat("password1!").doesNotMatch(PasswordPolicy.OWASP_BASIC_REGEX); // no uppercase
        assertThat("PASSWORD1!").doesNotMatch(PasswordPolicy.OWASP_BASIC_REGEX); // no lowercase
        assertThat("Password!!").doesNotMatch(PasswordPolicy.OWASP_BASIC_REGEX); // no digit
        assertThat("Password12").doesNotMatch(PasswordPolicy.OWASP_BASIC_REGEX); // no special
    }

    @Test
    void registerRequest_rejectsWeakPassword() {
        RegisterRequest weak = new RegisterRequest(
                "Weak",
                "User",
                "weak.validation@wasac.local",
                "1900000000000002",
                "+250788400002",
                "password1");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(weak);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v ->
                "password".equals(v.getPropertyPath().toString())
                        && PasswordPolicy.MESSAGE.equals(v.getMessage()));
    }

    @Test
    void createUserRequest_rejectsWeakPassword() {
        CreateUserRequest weak = new CreateUserRequest(
                "Admin",
                "Created",
                "admin.created@wasac.local",
                "1900000000000003",
                "+250788400003",
                "password1",
                Role.OPERATOR,
                UserStatus.ACTIVE);

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(weak);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v ->
                "password".equals(v.getPropertyPath().toString())
                        && PasswordPolicy.MESSAGE.equals(v.getMessage()));
    }

    @Test
    void registerRequest_rejectsInvalidRwandaPhoneFormat() {
        RegisterRequest invalidPhone = new RegisterRequest(
                "Valid",
                "User",
                "phone.validation@wasac.local",
                "1900000000000011",
                "0788457394",
                "StrongPass1!");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(invalidPhone);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v ->
                "phoneNumber".equals(v.getPropertyPath().toString())
                        && InputValidationPolicy.RW_PHONE_MESSAGE.equals(v.getMessage()));
    }

    @Test
    void createUserRequest_rejectsShortFirstName() {
        CreateUserRequest invalidName = new CreateUserRequest(
                "A",
                "Created",
                "name.validation@wasac.local",
                "1900000000000012",
                "+250788400011",
                "StrongPass1!",
                Role.OPERATOR,
                UserStatus.ACTIVE);

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(invalidName);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> "firstName".equals(v.getPropertyPath().toString()));
    }

    @Test
    void resetPassword_rejectsExpiredToken() {
        passwordResetTokenRepository.save(PasswordResetToken.builder()
                .token("expired-token")
                .user(resetUser)
                .expiresAt(LocalDateTime.now().minusMinutes(1))
                .build());

        assertThatThrownBy(() -> authService.resetPassword(
                new ResetPasswordRequest("expired-token", "StrongPass2@")))
                .isInstanceOf(TokenExpiredException.class)
                .hasMessageContaining("expired");
    }

    @Test
    void resetPassword_updatesPasswordForStrongPassword() {
        passwordResetTokenRepository.save(PasswordResetToken.builder()
                .token("valid-token")
                .user(resetUser)
                .expiresAt(LocalDateTime.now().plusMinutes(20))
                .build());

        authService.resetPassword(new ResetPasswordRequest("valid-token", "StrongPass2@"));

        User updated = userRepository.findById(resetUser.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("StrongPass2@", updated.getPassword())).isTrue();
    }
}
