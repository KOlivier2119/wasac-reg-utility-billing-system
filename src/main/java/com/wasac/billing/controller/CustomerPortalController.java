package com.wasac.billing.controller;

import com.wasac.billing.dto.billing.BillResponse;
import com.wasac.billing.dto.billing.NotificationResponse;
import com.wasac.billing.dto.billing.PaymentResponse;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.service.BillingService;
import com.wasac.billing.service.CustomerService;
import com.wasac.billing.service.NotificationService;
import com.wasac.billing.service.PaymentService;
import com.wasac.billing.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer")
@PreAuthorize("hasRole('CUSTOMER')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Customer")
@RequiredArgsConstructor
public class CustomerPortalController {

    private final BillingService billingService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;
    private final CustomerService customerService;
    private final UserService userService;

    @GetMapping("/bills")
    @Operation(summary = "View own bills")
    public List<BillResponse> myBills(@AuthenticationPrincipal UserDetails principal) {
        User user = userService.getUserByEmail(principal.getUsername());
        Long customerId = customerService.getCustomerForUser(user.getId()).getId();
        return billingService.findByCustomer(customerId);
    }

    @GetMapping("/payments")
    @Operation(summary = "View own payment history")
    public List<PaymentResponse> myPayments(@AuthenticationPrincipal UserDetails principal) {
        User user = userService.getUserByEmail(principal.getUsername());
        Long customerId = customerService.getCustomerForUser(user.getId()).getId();
        return paymentService.findByCustomer(customerId);
    }

    @GetMapping("/notifications")
    @Operation(summary = "View own notifications")
    public List<NotificationResponse> myNotifications(@AuthenticationPrincipal UserDetails principal) {
        User user = userService.getUserByEmail(principal.getUsername());
        Long customerId = customerService.getCustomerForUser(user.getId()).getId();
        return notificationService.findByCustomer(customerId);
    }
}
