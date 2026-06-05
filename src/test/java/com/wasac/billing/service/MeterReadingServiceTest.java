package com.wasac.billing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wasac.billing.dto.billing.CaptureReadingRequest;
import com.wasac.billing.dto.billing.CreateCustomerRequest;
import com.wasac.billing.dto.billing.CreateMeterRequest;
import com.wasac.billing.entity.Meter;
import com.wasac.billing.enums.EntityStatus;
import com.wasac.billing.enums.MeterType;
import com.wasac.billing.exception.DuplicateReadingException;
import com.wasac.billing.exception.InactiveMeterException;
import com.wasac.billing.exception.InvalidReadingException;
import com.wasac.billing.repository.MeterRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MeterReadingServiceTest {

    @Autowired
    private MeterReadingService meterReadingService;

    @Autowired
    private MeterService meterService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private MeterRepository meterRepository;

    private Long meterId;
    private LocalDate readingDate;

    @BeforeEach
    void setUp() {
        readingDate = LocalDate.of(2026, 3, 15);
        var customer = customerService.create(new CreateCustomerRequest(
                "Test Customer", "1100000000000003", "testcust@wasac.local",
                "+250700000099", "Kigali", null, null));
        var meter = meterService.create(new CreateMeterRequest(
                "TST-001", MeterType.WATER, LocalDate.of(2025, 1, 1), null, customer.id()));
        meterId = meter.id();
    }

    @Test
    void captureReading_succeedsWhenValid() {
        var response = meterReadingService.captureReading(
                new CaptureReadingRequest(meterId, new BigDecimal("100"), readingDate));

        assertThat(response.currentReading()).isEqualByComparingTo("100");
        assertThat(response.previousReading()).isEqualByComparingTo("0");
        assertThat(response.billingMonth()).isEqualTo(3);
        assertThat(response.billingYear()).isEqualTo(2026);
    }

    @Test
    void captureReading_rejectsWhenCurrentNotGreaterThanPrevious() {
        meterReadingService.captureReading(
                new CaptureReadingRequest(meterId, new BigDecimal("100"), readingDate));

        assertThatThrownBy(() -> meterReadingService.captureReading(
                new CaptureReadingRequest(meterId, new BigDecimal("100"), readingDate.plusMonths(1))))
                .isInstanceOf(InvalidReadingException.class);
    }

    @Test
    void captureReading_rejectsDuplicatePeriod() {
        meterReadingService.captureReading(
                new CaptureReadingRequest(meterId, new BigDecimal("100"), readingDate));

        assertThatThrownBy(() -> meterReadingService.captureReading(
                new CaptureReadingRequest(meterId, new BigDecimal("200"), readingDate.withDayOfMonth(20))))
                .isInstanceOf(DuplicateReadingException.class);
    }

    @Test
    void captureReading_rejectsInactiveMeter() {
        Meter meter = meterRepository.findById(meterId).orElseThrow();
        meter.setStatus(EntityStatus.INACTIVE);
        meterRepository.save(meter);

        assertThatThrownBy(() -> meterReadingService.captureReading(
                new CaptureReadingRequest(meterId, new BigDecimal("50"), readingDate)))
                .isInstanceOf(InactiveMeterException.class);
    }
}
