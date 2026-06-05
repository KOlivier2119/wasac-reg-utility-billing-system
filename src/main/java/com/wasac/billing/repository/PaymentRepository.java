package com.wasac.billing.repository;

import com.wasac.billing.entity.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBillCustomerIdOrderByPaymentDateDesc(Long customerId);
}
