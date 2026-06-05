package com.wasac.billing.service;

import com.wasac.billing.dto.billing.CreateCustomerRequest;
import com.wasac.billing.dto.billing.CustomerResponse;
import com.wasac.billing.entity.Customer;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.EntityStatus;
import com.wasac.billing.exception.DuplicateCustomerException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CustomerResponse findById(Long id) {
        return toResponse(getCustomer(id));
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        String nationalId = request.nationalId().trim();
        String email = request.email().trim().toLowerCase();

        if (customerRepository.existsByNationalId(nationalId)) {
            throw new DuplicateCustomerException("Customer with national ID already exists: " + nationalId);
        }
        if (customerRepository.existsByEmail(email)) {
            throw new DuplicateCustomerException("Customer with email already exists: " + email);
        }

        User linkedUser = null;
        if (request.userId() != null) {
            linkedUser = userRepository.findById(request.userId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));
        }

        Customer customer = Customer.builder()
                .fullNames(request.fullNames().trim())
                .nationalId(nationalId)
                .email(email)
                .phoneNumber(request.phoneNumber().trim())
                .address(request.address().trim())
                .status(request.status() != null ? request.status() : EntityStatus.ACTIVE)
                .user(linkedUser)
                .build();

        return toResponse(customerRepository.save(customer));
    }

    public Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    public Customer getCustomerForUser(Long userId) {
        return customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No customer profile linked to user: " + userId));
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullNames(),
                customer.getNationalId(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getStatus(),
                customer.getUser() != null ? customer.getUser().getId() : null);
    }
}
