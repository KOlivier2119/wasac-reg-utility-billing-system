package com.wasac.billing.service;

import com.wasac.billing.dto.billing.CreateTariffRequest;
import com.wasac.billing.dto.billing.TariffResponse;
import com.wasac.billing.dto.billing.TariffTierRequest;
import com.wasac.billing.dto.billing.TariffTierResponse;
import com.wasac.billing.entity.TariffPlan;
import com.wasac.billing.entity.TariffTier;
import com.wasac.billing.enums.MeterType;
import com.wasac.billing.enums.TariffType;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.TariffPlanRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TariffService {

    private final TariffPlanRepository tariffPlanRepository;

    @Transactional(readOnly = true)
    public List<TariffResponse> findAll() {
        return tariffPlanRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TariffResponse findById(Long id) {
        return toResponse(getTariff(id));
    }

    @Transactional
    public TariffResponse create(CreateTariffRequest request) {
        if (request.tariffType() == TariffType.FLAT && request.flatRate() == null) {
            throw new IllegalArgumentException("Flat rate is required for FLAT tariff type");
        }
        if (request.tariffType() == TariffType.TIER
                && (request.tiers() == null || request.tiers().isEmpty())) {
            throw new IllegalArgumentException("At least one tier is required for TIER tariff type");
        }

        int version = tariffPlanRepository.findTopByMeterTypeOrderByVersionDesc(request.meterType())
                .map(t -> t.getVersion() + 1)
                .orElse(1);

        tariffPlanRepository.findTopByMeterTypeOrderByVersionDesc(request.meterType())
                .filter(t -> t.getEffectiveTo() == null)
                .ifPresent(previous -> {
                    previous.setEffectiveTo(request.effectiveFrom().minusDays(1));
                    tariffPlanRepository.save(previous);
                });

        TariffPlan plan = TariffPlan.builder()
                .name(request.name().trim())
                .meterType(request.meterType())
                .tariffType(request.tariffType())
                .version(version)
                .effectiveFrom(request.effectiveFrom())
                .flatRate(request.flatRate())
                .fixedCharge(request.fixedCharge())
                .vatRate(request.vatRate())
                .penaltyRate(request.penaltyRate())
                .penaltyGraceDays(request.penaltyGraceDays())
                .build();

        if (request.tiers() != null) {
            for (TariffTierRequest tierReq : request.tiers()) {
                TariffTier tier = TariffTier.builder()
                        .tariffPlan(plan)
                        .minUnits(tierReq.minUnits())
                        .maxUnits(tierReq.maxUnits())
                        .pricePerUnit(tierReq.pricePerUnit())
                        .build();
                plan.getTiers().add(tier);
            }
        }

        return toResponse(tariffPlanRepository.save(plan));
    }

    public TariffPlan getApplicableTariff(MeterType meterType, LocalDate periodStart) {
        List<TariffPlan> applicable = tariffPlanRepository.findApplicableTariffs(meterType, periodStart);
        if (applicable.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No applicable tariff found for " + meterType + " on " + periodStart);
        }
        return applicable.getFirst();
    }

    public TariffPlan getTariff(Long id) {
        return tariffPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tariff not found: " + id));
    }

    private TariffResponse toResponse(TariffPlan plan) {
        List<TariffTierResponse> tiers = plan.getTiers().stream()
                .map(t -> new TariffTierResponse(t.getId(), t.getMinUnits(), t.getMaxUnits(), t.getPricePerUnit()))
                .toList();
        return new TariffResponse(
                plan.getId(),
                plan.getName(),
                plan.getMeterType(),
                plan.getTariffType(),
                plan.getVersion(),
                plan.getEffectiveFrom(),
                plan.getEffectiveTo(),
                plan.getFlatRate(),
                plan.getFixedCharge(),
                plan.getVatRate(),
                plan.getPenaltyRate(),
                plan.getPenaltyGraceDays(),
                tiers);
    }
}
