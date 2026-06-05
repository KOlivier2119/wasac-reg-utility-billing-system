package com.wasac.billing.controller;

import com.wasac.billing.dto.billing.BillResponse;
import com.wasac.billing.dto.billing.PaymentResponse;
import com.wasac.billing.dto.billing.RecordPaymentRequest;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.service.BillingService;
import com.wasac.billing.service.PaymentService;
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
@RequestMapping("/api/finance")
@PreAuthorize("hasRole('FINANCE')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Finance")
@RequiredArgsConstructor
public class FinanceController {

    private final BillingService billingService;
    private final PaymentService paymentService;
    private final UserService userService;

    @GetMapping("/bills")
    @Operation(summary = "List all bills")
    public List<BillResponse> findAllBills() {
        return billingService.findAll();
    }

    @PostMapping("/bills/{id}/approve")
    @Operation(summary = "Approve a bill")
    public BillResponse approveBill(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        User approver = userService.getUserByEmail(principal.getUsername());
        return billingService.approveBill(id, approver);
    }

    @GetMapping("/payments")
    @Operation(summary = "List all payments")
    public List<PaymentResponse> findAllPayments() {
        return paymentService.findAll();
    }

    @PostMapping("/payments")
    @Operation(summary = "Record a customer payment")
    public PaymentResponse recordPayment(
            @Valid @RequestBody RecordPaymentRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User recorder = userService.getUserByEmail(principal.getUsername());
        return paymentService.recordPayment(request, recorder);
    }
}
