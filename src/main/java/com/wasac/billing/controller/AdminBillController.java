package com.wasac.billing.controller;

import com.wasac.billing.dto.billing.BillResponse;
import com.wasac.billing.dto.billing.GenerateBillRequest;
import com.wasac.billing.dto.billing.NotificationResponse;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.service.BillingService;
import com.wasac.billing.service.NotificationService;
import com.wasac.billing.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/bills")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Bills")
@RequiredArgsConstructor
public class AdminBillController {

    private final BillingService billingService;
    private final NotificationService notificationService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "List all bills")
    public List<BillResponse> findAll() {
        return billingService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get bill by ID")
    public BillResponse findById(@PathVariable Long id) {
        return billingService.findById(id);
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate a monthly bill for a customer")
    public BillResponse generate(@Valid @RequestBody GenerateBillRequest request) {
        return billingService.generateBill(request);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a bill")
    public BillResponse approve(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        User approver = userService.getUserByEmail(principal.getUsername());
        return billingService.approveBill(id, approver);
    }

    @GetMapping("/notifications")
    @Operation(summary = "List all notifications")
    public List<NotificationResponse> notifications() {
        return notificationService.findAll();
    }
}
