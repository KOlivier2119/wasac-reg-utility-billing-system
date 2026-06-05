package com.wasac.billing.service;

import com.wasac.billing.dto.billing.BillLineItemResponse;
import com.wasac.billing.dto.billing.BillResponse;
import com.wasac.billing.dto.billing.GenerateBillRequest;
import com.wasac.billing.entity.Bill;
import com.wasac.billing.entity.BillLineItem;
import com.wasac.billing.entity.Customer;
import com.wasac.billing.entity.Meter;
import com.wasac.billing.entity.MeterReading;
import com.wasac.billing.entity.TariffPlan;
import com.wasac.billing.entity.TariffTier;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.BillStatus;
import com.wasac.billing.enums.EntityStatus;
import com.wasac.billing.enums.TariffType;
import com.wasac.billing.exception.BillNotApprovableException;
import com.wasac.billing.exception.InactiveCustomerException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.BillRepository;
import com.wasac.billing.repository.MeterReadingRepository;
import com.wasac.billing.repository.MeterRepository;
import com.wasac.billing.service.mail.MailService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BillingService {

    private final BillRepository billRepository;
    private final CustomerService customerService;
    private final MeterRepository meterRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final TariffService tariffService;
    private final MailService mailService;

    @Transactional(readOnly = true)
    public List<BillResponse> findAll() {
        return billRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BillResponse> findByCustomer(Long customerId) {
        return billRepository.findByCustomerIdOrderByBillingYearDescBillingMonthDesc(customerId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BillResponse findById(Long id) {
        return toResponse(getBill(id));
    }

    @Transactional
    public BillResponse generateBill(GenerateBillRequest request) {
        Customer customer = customerService.getCustomer(request.customerId());

        if (customer.getStatus() != EntityStatus.ACTIVE) {
            throw new InactiveCustomerException(
                    "Inactive customers cannot receive bills: " + customer.getFullNames());
        }

        if (billRepository.findByCustomerIdAndBillingMonthAndBillingYear(
                customer.getId(), request.billingMonth(), request.billingYear()).isPresent()) {
            throw new IllegalStateException(
                    "Bill already exists for customer in " + request.billingMonth() + "/" + request.billingYear());
        }

        List<Meter> meters = meterRepository.findByCustomerId(customer.getId());
        if (meters.isEmpty()) {
            throw new IllegalStateException("Customer has no meters assigned");
        }

        LocalDate periodStart = LocalDate.of(request.billingYear(), request.billingMonth(), 1);
        Bill bill = Bill.builder()
                .customer(customer)
                .billingMonth(request.billingMonth())
                .billingYear(request.billingYear())
                .status(BillStatus.DRAFT)
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<BillLineItem> lineItems = new ArrayList<>();

        for (Meter meter : meters) {
            if (meter.getStatus() != EntityStatus.ACTIVE) {
                continue;
            }

            MeterReading reading = meterReadingRepository
                    .findByMeterIdAndBillingMonthAndBillingYear(
                            meter.getId(), request.billingMonth(), request.billingYear())
                    .orElseThrow(() -> new IllegalStateException(
                            "No reading found for meter " + meter.getMeterNumber()
                                    + " in " + request.billingMonth() + "/" + request.billingYear()));

            BigDecimal consumption = reading.getCurrentReading().subtract(reading.getPreviousReading());
            TariffPlan tariff = tariffService.getApplicableTariff(meter.getMeterType(), periodStart);
            BigDecimal lineAmount = calculateLineAmount(consumption, tariff);

            BillLineItem lineItem = BillLineItem.builder()
                    .bill(bill)
                    .meter(meter)
                    .consumption(consumption)
                    .lineAmount(lineAmount)
                    .build();
            lineItems.add(lineItem);
            totalAmount = totalAmount.add(lineAmount);
        }

        bill.setLineItems(lineItems);
        bill.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        bill.setAmountPaid(BigDecimal.ZERO);
        bill.setOutstandingBalance(bill.getTotalAmount());

        Bill saved = billRepository.save(bill);
        mailService.sendBillGeneratedEmail(
                customer.getEmail(),
                customer.getFullNames(),
                formatBillingPeriod(saved.getBillingMonth(), saved.getBillingYear()),
                saved.getTotalAmount(),
                saved.getOutstandingBalance());
        return toResponse(saved);
    }

    @Transactional
    public BillResponse approveBill(Long billId, User approver) {
        Bill bill = getBill(billId);

        if (bill.getStatus() != BillStatus.DRAFT && bill.getStatus() != BillStatus.PENDING_APPROVAL) {
            throw new BillNotApprovableException(
                    "Bill cannot be approved in status: " + bill.getStatus());
        }

        bill.setStatus(BillStatus.APPROVED);
        bill.setApprovedAt(LocalDateTime.now());
        bill.setApprovedBy(approver);

        return toResponse(billRepository.save(bill));
    }

    public Bill getBill(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + id));
    }

    private BigDecimal calculateLineAmount(BigDecimal consumption, TariffPlan tariff) {
        BigDecimal consumptionCost;

        if (tariff.getTariffType() == TariffType.FLAT) {
            consumptionCost = consumption.multiply(tariff.getFlatRate());
        } else {
            consumptionCost = calculateTierCost(consumption, tariff.getTiers());
        }

        BigDecimal subtotal = consumptionCost.add(tariff.getFixedCharge());
        BigDecimal vat = subtotal.multiply(tariff.getVatRate());
        return subtotal.add(vat).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateTierCost(BigDecimal consumption, List<TariffTier> tiers) {
        BigDecimal remaining = consumption;
        BigDecimal total = BigDecimal.ZERO;

        List<TariffTier> sorted = tiers.stream()
                .sorted((a, b) -> a.getMinUnits().compareTo(b.getMinUnits()))
                .toList();

        for (TariffTier tier : sorted) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal tierMax = tier.getMaxUnits() != null
                    ? tier.getMaxUnits().subtract(tier.getMinUnits())
                    : remaining;
            BigDecimal unitsInTier = remaining.min(tierMax);
            total = total.add(unitsInTier.multiply(tier.getPricePerUnit()));
            remaining = remaining.subtract(unitsInTier);
        }

        return total;
    }

    private static String formatBillingPeriod(int month, int year) {
        return String.format("%02d/%d", month, year);
    }

    private BillResponse toResponse(Bill bill) {
        List<BillLineItemResponse> lineItems = bill.getLineItems().stream()
                .map(li -> new BillLineItemResponse(
                        li.getId(),
                        li.getMeter().getId(),
                        li.getMeter().getMeterNumber(),
                        li.getConsumption(),
                        li.getLineAmount()))
                .toList();

        return new BillResponse(
                bill.getId(),
                bill.getCustomer().getId(),
                bill.getCustomer().getFullNames(),
                bill.getBillingMonth(),
                bill.getBillingYear(),
                bill.getStatus(),
                bill.getTotalAmount(),
                bill.getAmountPaid(),
                bill.getOutstandingBalance(),
                bill.getApprovedAt(),
                lineItems);
    }
}
