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

    private static final String PROFILE_ADDRESS_PLACEHOLDER = "Address to be updated";
    private static final String PROFILE_PHONE_PLACEHOLDER = "+250000000000";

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

    @Transactional
    public void ensureCustomerProfileForUser(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User must exist before provisioning a customer profile");
        }

        if (customerRepository.findByUserId(user.getId()).isPresent()) {
            return;
        }

        String nationalId = user.getNationalId().trim();
        String email = user.getEmail().trim().toLowerCase();
        String phoneNumber = normalizePhone(user.getPhoneNumber());
        String fullNames = user.getFullNames().trim();

        Customer existingByNationalId = customerRepository.findByNationalId(nationalId).orElse(null);
        Customer existingByEmail = customerRepository.findByEmail(email).orElse(null);

        if (existingByNationalId != null && existingByEmail != null
                && !existingByNationalId.getId().equals(existingByEmail.getId())) {
            throw new DuplicateCustomerException(
                    "Cannot auto-create customer profile because email and national ID belong to different customer records");
        }

        Customer existing = existingByNationalId != null ? existingByNationalId : existingByEmail;
        if (existing != null) {
            if (existing.getUser() != null && !existing.getUser().getId().equals(user.getId())) {
                throw new DuplicateCustomerException(
                        "Cannot link this account: customer profile is already linked to another user");
            }
            existing.setUser(user);
            customerRepository.save(existing);
            return;
        }

        Customer customer = Customer.builder()
                .fullNames(fullNames)
                .nationalId(nationalId)
                .email(email)
                .phoneNumber(phoneNumber)
                .address(PROFILE_ADDRESS_PLACEHOLDER)
                .status(EntityStatus.ACTIVE)
                .user(user)
                .build();
        customerRepository.save(customer);
    }

    private String normalizePhone(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return PROFILE_PHONE_PLACEHOLDER;
        }
        return phoneNumber.trim();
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
