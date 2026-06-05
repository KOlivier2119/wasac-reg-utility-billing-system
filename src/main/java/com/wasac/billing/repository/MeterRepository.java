package com.wasac.billing.repository;

import com.wasac.billing.entity.Meter;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeterRepository extends JpaRepository<Meter, Long> {

    boolean existsByMeterNumber(String meterNumber);

    List<Meter> findByCustomerId(Long customerId);
}
