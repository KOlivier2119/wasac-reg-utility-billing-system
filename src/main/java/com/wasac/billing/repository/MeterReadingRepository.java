package com.wasac.billing.repository;

import com.wasac.billing.entity.MeterReading;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {

    boolean existsByMeterIdAndBillingMonthAndBillingYear(Long meterId, int billingMonth, int billingYear);

    Optional<MeterReading> findFirstByMeterIdOrderByReadingDateDesc(Long meterId);

    Optional<MeterReading> findByMeterIdAndBillingMonthAndBillingYear(
            Long meterId, int billingMonth, int billingYear);
}
