package com.wasac.billing.service;

import com.wasac.billing.dto.billing.PaymentResponse;
import com.wasac.billing.dto.billing.RecordPaymentRequest;
import com.wasac.billing.entity.Bill;
import com.wasac.billing.entity.Payment;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.BillStatus;
import com.wasac.billing.enums.EntityStatus;
import com.wasac.billing.exception.BillNotApprovableException;
import com.wasac.billing.exception.InactiveCustomerException;
import com.wasac.billing.exception.InsufficientPaymentException;
import com.wasac.billing.repository.BillRepository;
import com.wasac.billing.repository.PaymentRepository;
import com.wasac.billing.service.mail.MailService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;
    private final BillingService billingService;
    private final MailService mailService;

    public List<PaymentResponse> findAll() {
        return paymentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<PaymentResponse> findByCustomer(Long customerId) {
        return paymentRepository.findByBillCustomerIdOrderByPaymentDateDesc(customerId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public PaymentResponse recordPayment(RecordPaymentRequest request, User recordedBy) {
        Bill bill = billingService.getBill(request.billId());

        if (bill.getCustomer().getStatus() != EntityStatus.ACTIVE) {
            throw new InactiveCustomerException(
                    "Cannot record payment for inactive customer: " + bill.getCustomer().getFullNames());
        }

        if (bill.getStatus() != BillStatus.APPROVED) {
            throw new BillNotApprovableException(
                    "Payments can only be recorded for APPROVED bills. Current status: " + bill.getStatus());
        }

        if (request.amountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InsufficientPaymentException("Payment amount must be greater than zero");
        }

        Payment payment = Payment.builder()
                .bill(bill)
                .amountPaid(request.amountPaid().setScale(2, RoundingMode.HALF_UP))
                .paymentMethod(request.paymentMethod())
                .paymentDate(request.paymentDate())
                .recordedBy(recordedBy)
                .build();
        paymentRepository.save(payment);

        BigDecimal newAmountPaid = bill.getAmountPaid().add(payment.getAmountPaid());
        bill.setAmountPaid(newAmountPaid);
        bill.setOutstandingBalance(bill.getTotalAmount().subtract(newAmountPaid)
                .setScale(2, RoundingMode.HALF_UP));

        boolean fullyPaid = bill.getOutstandingBalance().compareTo(BigDecimal.ZERO) <= 0;
        if (fullyPaid) {
            bill.setOutstandingBalance(BigDecimal.ZERO);
            bill.setStatus(BillStatus.PAID);
        }

        billRepository.save(bill);

        if (fullyPaid) {
            var customer = bill.getCustomer();
            mailService.sendPaymentCompleteEmail(
                    customer.getEmail(),
                    customer.getFullNames(),
                    String.format("%02d/%d", bill.getBillingMonth(), bill.getBillingYear()),
                    bill.getTotalAmount(),
                    bill.getAmountPaid());
        }

        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBill().getId(),
                payment.getAmountPaid(),
                payment.getPaymentMethod(),
                payment.getPaymentDate());
    }
}
