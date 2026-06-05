package com.wasac.billing.controller;

import com.wasac.billing.dto.common.MessageResponse;
import com.wasac.billing.entity.auth.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Example protected endpoints demonstrating JWT authentication and role-based access.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "User", description = "Authenticated user profile and admin sample endpoint")
@SecurityRequirement(name = "bearerAuth")
public class MeController {

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public Map<String, Object> currentUser(@AuthenticationPrincipal User user) {
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("id", user.getId());
        profile.put("firstName", user.getFirstName());
        profile.put("lastName", user.getLastName());
        profile.put("email", user.getEmail());
        profile.put("nationalId", user.getNationalId());
        profile.put("phoneNumber", user.getPhoneNumber());
        profile.put("role", user.getRole());
        profile.put("status", user.getStatus());
        return profile;
    }

    @GetMapping("/admin/ping")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin-only health check")
    public MessageResponse adminOnly() {
        return new MessageResponse("Hello ADMIN — this endpoint requires ROLE_ADMIN.");
    }
}
