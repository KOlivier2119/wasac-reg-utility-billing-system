package com.wasac.billing.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wasac.billing.dto.auth.OtpVerifyRequest;
import com.wasac.billing.entity.Customer;
import com.wasac.billing.entity.auth.OtpCode;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.OtpPurpose;
import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.OtpCodeRepository;
import com.wasac.billing.repository.UserRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OtpProvisioningServiceTest {

    @Autowired
    private OtpService otpService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OtpCodeRepository otpCodeRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void verifyEmailOtp_createsLinkedCustomerProfile() {
        User user = userRepository.save(User.builder()
                .firstName("Portal")
                .lastName("Customer")
                .email("portal.customer@wasac.local")
                .nationalId("1300000000000001")
                .phoneNumber("+250788111111")
                .password(passwordEncoder.encode("StrongPass1!"))
                .role(Role.CUSTOMER)
                .status(UserStatus.INACTIVE)
                .build());

        otpCodeRepository.save(OtpCode.builder()
                .email(user.getEmail())
                .code("123456")
                .purpose(OtpPurpose.EMAIL_VERIFICATION)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .build());

        otpService.verifyOtp(new OtpVerifyRequest(user.getEmail(), "123456", OtpPurpose.EMAIL_VERIFICATION));

        User updated = userRepository.findById(user.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(UserStatus.ACTIVE);

        Customer customer = customerRepository.findByUserId(user.getId()).orElseThrow();
        assertThat(customer.getEmail()).isEqualTo(user.getEmail());
        assertThat(customer.getNationalId()).isEqualTo(user.getNationalId());
        assertThat(customer.getFullNames()).isEqualTo(user.getFullNames());
        assertThat(customer.getAddress()).isEqualTo("Address to be updated");
    }

    @Test
    void verifyEmailOtp_linksExistingCustomerByNationalIdWithoutDuplicate() {
        User user = userRepository.save(User.builder()
                .firstName("Existing")
                .lastName("Profile")
                .email("existing.profile@wasac.local")
                .nationalId("1300000000000002")
                .phoneNumber("+250788222222")
                .password(passwordEncoder.encode("StrongPass1!"))
                .role(Role.CUSTOMER)
                .status(UserStatus.INACTIVE)
                .build());

        customerRepository.save(Customer.builder()
                .fullNames(user.getFullNames())
                .nationalId(user.getNationalId())
                .email(user.getEmail())
                .phoneNumber("+250788222222")
                .address("Kigali")
                .build());

        otpCodeRepository.save(OtpCode.builder()
                .email(user.getEmail())
                .code("654321")
                .purpose(OtpPurpose.EMAIL_VERIFICATION)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .build());

        otpService.verifyOtp(new OtpVerifyRequest(user.getEmail(), "654321", OtpPurpose.EMAIL_VERIFICATION));

        assertThat(customerRepository.findAll()).hasSize(1);
        Customer linked = customerRepository.findByUserId(user.getId()).orElseThrow();
        assertThat(linked.getNationalId()).isEqualTo(user.getNationalId());
    }
}
