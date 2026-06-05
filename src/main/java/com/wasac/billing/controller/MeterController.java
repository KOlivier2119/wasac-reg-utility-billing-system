package com.wasac.billing.controller;

import com.wasac.billing.dto.billing.CreateMeterRequest;
import com.wasac.billing.dto.billing.MeterResponse;
import com.wasac.billing.service.MeterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/meters")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Meters")
@RequiredArgsConstructor
public class MeterController {

    private final MeterService meterService;

    @GetMapping
    @Operation(summary = "List all meters")
    public List<MeterResponse> findAll() {
        return meterService.findAll();
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List meters for a customer")
    public List<MeterResponse> findByCustomer(@PathVariable Long customerId) {
        return meterService.findByCustomer(customerId);
    }

    @PostMapping
    @Operation(summary = "Assign a meter to a customer")
    public MeterResponse create(@Valid @RequestBody CreateMeterRequest request) {
        return meterService.create(request);
    }
}
