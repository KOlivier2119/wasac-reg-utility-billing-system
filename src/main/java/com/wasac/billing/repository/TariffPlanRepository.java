package com.wasac.billing.repository;

import com.wasac.billing.entity.TariffPlan;
import com.wasac.billing.enums.MeterType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TariffPlanRepository extends JpaRepository<TariffPlan, Long> {

    Optional<TariffPlan> findTopByMeterTypeOrderByVersionDesc(MeterType meterType);

    @Query("""
            SELECT DISTINCT t FROM TariffPlan t LEFT JOIN FETCH t.tiers
            WHERE t.meterType = :meterType
              AND t.effectiveFrom <= :periodStart
              AND (t.effectiveTo IS NULL OR t.effectiveTo >= :periodStart)
            ORDER BY t.version DESC
            """)
    List<TariffPlan> findApplicableTariffs(
            @Param("meterType") MeterType meterType,
            @Param("periodStart") LocalDate periodStart);

    List<TariffPlan> findByMeterTypeOrderByVersionDesc(MeterType meterType);
}
