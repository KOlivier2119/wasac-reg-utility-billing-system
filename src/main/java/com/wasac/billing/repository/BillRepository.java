package com.wasac.billing.repository;

import com.wasac.billing.entity.Bill;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByCustomerIdAndBillingMonthAndBillingYear(
            Long customerId, int billingMonth, int billingYear);

    List<Bill> findByCustomerIdOrderByBillingYearDescBillingMonthDesc(Long customerId);
}
