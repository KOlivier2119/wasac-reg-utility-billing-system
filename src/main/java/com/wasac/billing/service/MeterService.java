package com.wasac.billing.service;

import com.wasac.billing.dto.billing.CreateMeterRequest;
import com.wasac.billing.dto.billing.MeterResponse;
import com.wasac.billing.entity.Meter;
import com.wasac.billing.enums.EntityStatus;
import com.wasac.billing.exception.DuplicateMeterException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.MeterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MeterService {

    private final MeterRepository meterRepository;
    private final CustomerService customerService;

    public List<MeterResponse> findAll() {
        return meterRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<MeterResponse> findByCustomer(Long customerId) {
        return meterRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public MeterResponse create(CreateMeterRequest request) {
        String meterNumber = request.meterNumber().trim();
        if (meterRepository.existsByMeterNumber(meterNumber)) {
            throw new DuplicateMeterException("Meter number already exists: " + meterNumber);
        }

        Meter meter = Meter.builder()
                .meterNumber(meterNumber)
                .meterType(request.meterType())
                .installationDate(request.installationDate())
                .status(request.status() != null ? request.status() : EntityStatus.ACTIVE)
                .customer(customerService.getCustomer(request.customerId()))
                .build();

        return toResponse(meterRepository.save(meter));
    }

    public Meter getMeter(Long id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found: " + id));
    }

    private MeterResponse toResponse(Meter meter) {
        return new MeterResponse(
                meter.getId(),
                meter.getMeterNumber(),
                meter.getMeterType(),
                meter.getInstallationDate(),
                meter.getStatus(),
                meter.getCustomer().getId());
    }
}
