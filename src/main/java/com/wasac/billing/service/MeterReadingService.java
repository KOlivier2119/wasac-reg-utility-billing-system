package com.wasac.billing.service;

import com.wasac.billing.dto.billing.CaptureReadingRequest;
import com.wasac.billing.dto.billing.MeterReadingResponse;
import com.wasac.billing.entity.Meter;
import com.wasac.billing.entity.MeterReading;
import com.wasac.billing.enums.EntityStatus;
import com.wasac.billing.exception.DuplicateReadingException;
import com.wasac.billing.exception.InactiveMeterException;
import com.wasac.billing.exception.InvalidReadingException;
import com.wasac.billing.repository.MeterReadingRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MeterReadingService {

    private final MeterReadingRepository meterReadingRepository;
    private final MeterService meterService;

    public List<MeterReadingResponse> findAll() {
        return meterReadingRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public MeterReadingResponse captureReading(CaptureReadingRequest request) {
        Meter meter = meterService.getMeter(request.meterId());

        if (meter.getStatus() != EntityStatus.ACTIVE) {
            throw new InactiveMeterException("Cannot capture reading for inactive meter: " + meter.getMeterNumber());
        }

        int billingMonth = request.readingDate().getMonthValue();
        int billingYear = request.readingDate().getYear();

        if (meterReadingRepository.existsByMeterIdAndBillingMonthAndBillingYear(
                meter.getId(), billingMonth, billingYear)) {
            throw new DuplicateReadingException(
                    "A reading already exists for meter " + meter.getMeterNumber()
                            + " in " + billingMonth + "/" + billingYear);
        }

        BigDecimal previousReading = meterReadingRepository
                .findFirstByMeterIdOrderByReadingDateDesc(meter.getId())
                .map(MeterReading::getCurrentReading)
                .orElse(BigDecimal.ZERO);

        BigDecimal currentReading = request.currentReading();
        if (currentReading.compareTo(previousReading) <= 0) {
            throw new InvalidReadingException(
                    "Current reading must be greater than previous reading ("
                            + previousReading + ")");
        }

        MeterReading reading = MeterReading.builder()
                .meter(meter)
                .previousReading(previousReading)
                .currentReading(currentReading)
                .readingDate(request.readingDate())
                .billingMonth(billingMonth)
                .billingYear(billingYear)
                .build();

        return toResponse(meterReadingRepository.save(reading));
    }

    private MeterReadingResponse toResponse(MeterReading reading) {
        return new MeterReadingResponse(
                reading.getId(),
                reading.getMeter().getId(),
                reading.getPreviousReading(),
                reading.getCurrentReading(),
                reading.getReadingDate(),
                reading.getBillingMonth(),
                reading.getBillingYear());
    }
}
