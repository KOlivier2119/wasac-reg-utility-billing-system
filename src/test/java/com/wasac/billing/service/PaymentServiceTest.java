package com.wasac.billing.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wasac.billing.dto.billing.CaptureReadingRequest;
import com.wasac.billing.dto.billing.CreateCustomerRequest;
import com.wasac.billing.dto.billing.CreateMeterRequest;
import com.wasac.billing.dto.billing.CreateTariffRequest;
import com.wasac.billing.dto.billing.GenerateBillRequest;
import com.wasac.billing.dto.billing.RecordPaymentRequest;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.BillStatus;
import com.wasac.billing.enums.MeterType;
import com.wasac.billing.enums.PaymentMethod;
import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.TariffType;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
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
class PaymentServiceTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private BillingService billingService;

    @Autowired
    private MeterReadingService meterReadingService;

    @Autowired
    private MeterService meterService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private TariffService tariffService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User financeUser;
    private Long billId;
    private BigDecimal totalAmount;

    @BeforeEach
    void setUp() {
        financeUser = userRepository.save(User.builder()
                .firstName("Test").lastName("Finance")
                .email("testfinance@wasac.local")
                .nationalId("2200000000000001")
                .password(passwordEncoder.encode("pass12345"))
                .role(Role.FINANCE)
                .status(UserStatus.ACTIVE)
                .build());

        tariffService.create(new CreateTariffRequest(
                "Pay Test Tariff", MeterType.WATER, TariffType.FLAT,
                LocalDate.of(2025, 1, 1), new BigDecimal("100"), new BigDecimal("50"),
                BigDecimal.ZERO, BigDecimal.ZERO, 0, null));

        var customer = customerService.create(new CreateCustomerRequest(
                "Pay Customer", "PAY-NID-001", "paycust@wasac.local",
                "+250700000088", "Kigali", null, null));
        var meter = meterService.create(new CreateMeterRequest(
                "PAY-MTR-001", MeterType.WATER, LocalDate.of(2025, 1, 1), null, customer.id()));

        meterReadingService.captureReading(new CaptureReadingRequest(
                meter.id(), new BigDecimal("50"), LocalDate.of(2026, 4, 10)));

        var bill = billingService.generateBill(new GenerateBillRequest(customer.id(), 4, 2026));
        billingService.approveBill(bill.id(), financeUser);
        billId = bill.id();
        totalAmount = bill.totalAmount();
    }

    @Test
    void recordPayment_supportsPartialPayment() {
        BigDecimal partial = totalAmount.divide(BigDecimal.valueOf(2), 2, java.math.RoundingMode.HALF_UP);
        paymentService.recordPayment(new RecordPaymentRequest(
                billId, partial, PaymentMethod.CASH, LocalDate.now()), financeUser);

        var updated = billingService.findById(billId);
        assertThat(updated.status()).isEqualTo(BillStatus.APPROVED);
        assertThat(updated.amountPaid()).isEqualByComparingTo(partial);
        assertThat(updated.outstandingBalance()).isEqualByComparingTo(totalAmount.subtract(partial));
    }

    @Test
    void recordPayment_marksBillPaidOnFullPayment() {
        paymentService.recordPayment(new RecordPaymentRequest(
                billId, totalAmount, PaymentMethod.MOBILE_MONEY, LocalDate.now()), financeUser);

        var updated = billingService.findById(billId);
        assertThat(updated.status()).isEqualTo(BillStatus.PAID);
        assertThat(updated.outstandingBalance()).isEqualByComparingTo("0");
    }
}
