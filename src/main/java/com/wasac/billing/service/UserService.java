package com.wasac.billing.service;

import com.wasac.billing.dto.user.CreateUserRequest;
import com.wasac.billing.dto.user.UpdateUserRequest;
import com.wasac.billing.dto.user.UserResponse;
import com.wasac.billing.entity.auth.User;
import com.wasac.billing.enums.UserStatus;
import com.wasac.billing.exception.EmailAlreadyUsedException;
import com.wasac.billing.exception.NationalIdAlreadyUsedException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UserResponse findById(Long id) {
        return toResponse(getUser(id));
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }

        String nationalId = request.nationalId().trim();
        if (userRepository.existsByNationalId(nationalId)) {
            throw new NationalIdAlreadyUsedException(nationalId);
        }

        User user = User.builder()
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .email(email)
                .nationalId(nationalId)
                .phoneNumber(request.phoneNumber())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .status(request.status() != null ? request.status() : UserStatus.ACTIVE)
                .build();
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = getUser(id);
        if (request.role() != null) {
            user.setRole(request.role());
        }
        if (request.status() != null) {
            user.setStatus(request.status());
        }
        if (request.phoneNumber() != null) {
            user.setPhoneNumber(request.phoneNumber());
        }
        return toResponse(userRepository.save(user));
    }

    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getNationalId(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getStatus());
    }
}
