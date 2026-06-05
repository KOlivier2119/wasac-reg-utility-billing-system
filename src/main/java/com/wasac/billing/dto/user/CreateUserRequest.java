package com.wasac.billing.dto.user;

import com.wasac.billing.enums.Role;
import com.wasac.billing.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "\\d{16}", message = "National ID must be exactly 16 digits")
                String nationalId,
        @Size(max = 20) String phoneNumber,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull Role role,
        UserStatus status
) {}
