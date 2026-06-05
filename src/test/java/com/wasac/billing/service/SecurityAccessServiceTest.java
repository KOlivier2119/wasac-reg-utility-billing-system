package com.wasac.billing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wasac.billing.dto.auth.LoginRequest;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SecurityAccessServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.save(User.builder()
                .firstName("Active")
                .lastName("Admin")
                .email("active.admin@wasac.local")
                .nationalId("2000000000000001")
                .password(passwordEncoder.encode("StrongPass1!"))
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build());

        userRepository.save(User.builder()
                .firstName("Inactive")
                .lastName("Customer")
                .email("inactive.customer@wasac.local")
                .nationalId("2000000000000002")
                .password(passwordEncoder.encode("StrongPass1!"))
                .role(Role.CUSTOMER)
                .status(UserStatus.INACTIVE)
                .build());
    }

    @Test
    void login_succeedsForActiveUser() {
        var response = authService.login(new LoginRequest("active.admin@wasac.local", "StrongPass1!"));
        assertThat(response.token()).isNotBlank();
        assertThat(response.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void login_rejectsWrongPassword() {
        assertThatThrownBy(() -> authService.login(
                new LoginRequest("active.admin@wasac.local", "WrongPass1!")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void login_rejectsInactiveUser() {
        assertThatThrownBy(() -> authService.login(
                new LoginRequest("inactive.customer@wasac.local", "StrongPass1!")))
                .isInstanceOf(DisabledException.class);
    }
}
