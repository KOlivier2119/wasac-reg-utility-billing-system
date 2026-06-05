package com.wasac.billing.controller;

import com.wasac.billing.dto.billing.CaptureReadingRequest;
import com.wasac.billing.dto.billing.MeterReadingResponse;
import com.wasac.billing.service.MeterReadingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/operator")
@PreAuthorize("hasRole('OPERATOR')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Operator")
@RequiredArgsConstructor
public class OperatorController {

    private final MeterReadingService meterReadingService;

    @GetMapping("/readings")
    @Operation(summary = "List all meter readings")
    public List<MeterReadingResponse> findAll() {
        return meterReadingService.findAll();
    }

    @PostMapping("/readings")
    @Operation(summary = "Capture a meter reading")
    public MeterReadingResponse capture(@Valid @RequestBody CaptureReadingRequest request) {
        return meterReadingService.captureReading(request);
    }
}
