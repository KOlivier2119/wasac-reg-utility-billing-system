package com.wasac.billing.repository;

import com.wasac.billing.entity.Customer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByNationalId(String nationalId);

    boolean existsByEmail(String email);

    Optional<Customer> findByUserId(Long userId);

    Optional<Customer> findByNationalId(String nationalId);

    Optional<Customer> findByEmail(String email);
}
