package com.wasac.billing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wasac.billing.dto.billing.CreateTariffRequest;
import com.wasac.billing.enums.MeterType;
import com.wasac.billing.enums.TariffType;
import com.wasac.billing.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TariffServiceTest {

    @Autowired
    private TariffService tariffService;

    @Test
    void createTariff_incrementsVersionAndClosesPrevious() {
        var first = tariffService.create(new CreateTariffRequest(
                "Test Water v1", MeterType.WATER, TariffType.FLAT,
                LocalDate.of(2025, 1, 1), new BigDecimal("400"), new BigDecimal("500"),
                new BigDecimal("0.18"), new BigDecimal("0.05"), 30, null));

        var second = tariffService.create(new CreateTariffRequest(
                "Test Water v2", MeterType.WATER, TariffType.FLAT,
                LocalDate.of(2026, 1, 1), new BigDecimal("500"), new BigDecimal("600"),
                new BigDecimal("0.18"), new BigDecimal("0.05"), 30, null));

        assertThat(first.version()).isEqualTo(1);
        assertThat(second.version()).isEqualTo(2);
        assertThat(tariffService.findById(first.id()).effectiveTo()).isEqualTo(LocalDate.of(2025, 12, 31));
    }

    @Test
    void getApplicableTariff_excludesFutureTariffs() {
        tariffService.create(new CreateTariffRequest(
                "Current Tariff", MeterType.ELECTRICITY, TariffType.FLAT,
                LocalDate.of(2025, 1, 1), new BigDecimal("300"), new BigDecimal("1000"),
                new BigDecimal("0.18"), new BigDecimal("0.05"), 30, null));

        tariffService.create(new CreateTariffRequest(
                "Future Tariff", MeterType.ELECTRICITY, TariffType.FLAT,
                LocalDate.of(2030, 1, 1), new BigDecimal("400"), new BigDecimal("1000"),
                new BigDecimal("0.18"), new BigDecimal("0.05"), 30, null));

        var applicable = tariffService.getApplicableTariff(MeterType.ELECTRICITY, LocalDate.of(2026, 6, 1));
        assertThat(applicable.getVersion()).isEqualTo(1);
        assertThat(applicable.getFlatRate()).isEqualByComparingTo("300");
    }

    @Test
    void getApplicableTariff_throwsWhenNoneFound() {
        assertThatThrownBy(() -> tariffService.getApplicableTariff(
                MeterType.WATER, LocalDate.of(2020, 1, 1)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
