package com.donation.Oplus.Model.Dtos;

import com.donation.Oplus.Model.Enums.InstitutionType;
import com.donation.Oplus.Model.Enums.Permission;
import com.donation.Oplus.Model.Enums.ROLE;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.util.Set;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Invalid email format")
            String email,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record RefreshTokenRequest(
            @NotBlank(message = "Refresh token is required")
            String refreshToken
    ) {}

    @Builder
    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            EmployeeProfile employee
    ) {
        public AuthResponse(String accessToken, String refreshToken, EmployeeProfile employee) {
            this(accessToken, refreshToken, "Bearer", employee);
        }
    }

    @Builder
    public record EmployeeProfile(
            String employeeId,
            String email,
            ROLE role,
            ROLE.AccountTier tier,
            String institutionId,
            InstitutionType institutionType,
            Set<Permission> permissions
    ) {}
}