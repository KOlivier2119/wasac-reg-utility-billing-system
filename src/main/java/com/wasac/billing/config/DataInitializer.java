package com.wasac.billing.config;

import com.wasac.billing.dto.billing.CaptureReadingRequest;
import com.wasac.billing.dto.billing.CreateCustomerRequest;
import com.wasac.billing.dto.billing.CreateMeterRequest;
import com.wasac.billing.dto.billing.CreateTariffRequest;
import com.wasac.billing.dto.billing.TariffTierRequest;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.MeterType;
import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.TariffType;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.service.CustomerService;
import com.wasac.billing.service.MeterReadingService;
import com.wasac.billing.service.MeterService;
import com.wasac.billing.service.TariffService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomerService customerService;
    private final MeterService meterService;
    private final TariffService tariffService;
    private final MeterReadingService meterReadingService;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.first-name}")
    private String adminFirstName;

    @Value("${app.admin.last-name}")
    private String adminLastName;

    @Override
    public void run(String... args) {
        seedUser(adminEmail, adminPassword, adminFirstName, adminLastName, Role.ADMIN,
                "1100000000000001", "+250780000001");
        seedUser("operator@wasac.local", "operator123", "Jean", "Operator", Role.OPERATOR,
                "1100000000000002", "+250780000002");
        seedUser("finance@wasac.local", "finance123", "Marie", "Finance", Role.FINANCE,
                "1100000000000003", "+250780000003");
        User customerUser = seedUser(
                "customer@wasac.local", "customer123", "Paul", "Customer", Role.CUSTOMER,
                "1100000000000004", "+250780000004");

        if (tariffService.findAll().isEmpty()) {
            seedTariffs();
        }

        if (customerService.findAll().isEmpty()) {
            seedCustomersAndMeters(customerUser);
        }
    }

    private User seedUser(
            String email, String password, String firstName, String lastName, Role role,
            String nationalId, String phone) {
        String normalized = email.trim().toLowerCase();
        return userRepository.findByEmail(normalized).orElseGet(() -> {
            User user = User.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .email(normalized)
                    .nationalId(nationalId)
                    .phoneNumber(phone)
                    .password(passwordEncoder.encode(password))
                    .role(role)
                    .status(UserStatus.ACTIVE)
                    .build();
            userRepository.save(user);
            log.info("Seeded {} account: {}", role, normalized);
            return user;
        });
    }

    private void seedTariffs() {
        tariffService.create(new CreateTariffRequest(
                "Water Flat Tariff v1",
                MeterType.WATER,
                TariffType.FLAT,
                LocalDate.of(2024, 1, 1),
                new BigDecimal("500"),
                new BigDecimal("1000"),
                new BigDecimal("0.18"),
                new BigDecimal("0.05"),
                30,
                null));

        tariffService.create(new CreateTariffRequest(
                "Electricity Tier Tariff v1",
                MeterType.ELECTRICITY,
                TariffType.TIER,
                LocalDate.of(2024, 1, 1),
                null,
                new BigDecimal("2000"),
                new BigDecimal("0.18"),
                new BigDecimal("0.05"),
                30,
                List.of(
                        new TariffTierRequest(BigDecimal.ZERO, new BigDecimal("100"), new BigDecimal("120")),
                        new TariffTierRequest(new BigDecimal("100"), null, new BigDecimal("180")))));

        tariffService.create(new CreateTariffRequest(
                "Water Flat Tariff v2 (Future)",
                MeterType.WATER,
                TariffType.FLAT,
                LocalDate.of(2027, 1, 1),
                new BigDecimal("600"),
                new BigDecimal("1200"),
                new BigDecimal("0.18"),
                new BigDecimal("0.05"),
                30,
                null));

        log.info("Seeded tariff plans");
    }

    private void seedCustomersAndMeters(User customerUser) {
        var customer1 = customerService.create(new CreateCustomerRequest(
                "Paul Customer",
                "1199887766554433",
                "customer@wasac.local",
                "+250788123456",
                "Kigali, Gasabo District",
                null,
                customerUser.getId()));

        customerService.create(new CreateCustomerRequest(
                "Alice Mukamana",
                "1199887766554434",
                "alice@wasac.local",
                "+250788654321",
                "Kigali, Kicukiro District",
                null,
                null));

        var waterMeter = meterService.create(new CreateMeterRequest(
                "WTR-001", MeterType.WATER, LocalDate.of(2023, 6, 1), null, customer1.id()));
        var elecMeter = meterService.create(new CreateMeterRequest(
                "ELC-001", MeterType.ELECTRICITY, LocalDate.of(2023, 6, 1), null, customer1.id()));

        LocalDate readingDate = LocalDate.now().withDayOfMonth(15);
        meterReadingService.captureReading(new CaptureReadingRequest(
                waterMeter.id(), new BigDecimal("150"), readingDate));
        meterReadingService.captureReading(new CaptureReadingRequest(
                elecMeter.id(), new BigDecimal("320"), readingDate));

        log.info("Seeded customers, meters, and sample readings");
    }
}
