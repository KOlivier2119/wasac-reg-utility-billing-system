package com.wasac.billing.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CustomerProvisioningServiceTest {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void ensureCustomerProfileForUser_isIdempotent() {
        User user = userRepository.save(User.builder()
                .firstName("Idempotent")
                .lastName("User")
                .email("idempotent.user@wasac.local")
                .nationalId("1300000000000003")
                .phoneNumber("+250788333333")
                .password(passwordEncoder.encode("StrongPass1!"))
                .role(Role.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build());

        customerService.ensureCustomerProfileForUser(user);
        customerService.ensureCustomerProfileForUser(user);

        assertThat(customerRepository.findAll()).hasSize(1);
        assertThat(customerRepository.findByUserId(user.getId())).isPresent();
    }

    @Test
    void ensureCustomerProfileForUser_usesPlaceholderPhoneWhenMissing() {
        User user = userRepository.save(User.builder()
                .firstName("NoPhone")
                .lastName("Customer")
                .email("nophone.customer@wasac.local")
                .nationalId("1300000000000004")
                .password(passwordEncoder.encode("StrongPass1!"))
                .role(Role.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build());

        customerService.ensureCustomerProfileForUser(user);

        var customer = customerRepository.findByUserId(user.getId()).orElseThrow();
        assertThat(customer.getPhoneNumber()).isEqualTo("+250000000000");
        assertThat(customer.getAddress()).isEqualTo("Address to be updated");
    }
}
