package com.wasac.billing.controller;

import com.wasac.billing.dto.billing.CreateTariffRequest;
import com.wasac.billing.dto.billing.TariffResponse;
import com.wasac.billing.service.TariffService;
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
@RequestMapping("/api/admin/tariffs")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Tariffs")
@RequiredArgsConstructor
public class TariffController {

    private final TariffService tariffService;

    @GetMapping
    @Operation(summary = "List all tariff plans")
    public List<TariffResponse> findAll() {
        return tariffService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get tariff plan by ID")
    public TariffResponse findById(@PathVariable Long id) {
        return tariffService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Configure a new tariff plan (versioned)")
    public TariffResponse create(@Valid @RequestBody CreateTariffRequest request) {
        return tariffService.create(request);
    }
}
