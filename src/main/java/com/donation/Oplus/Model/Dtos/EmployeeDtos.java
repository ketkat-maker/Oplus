package com.donation.Oplus.Model.Dtos;

import com.donation.Oplus.Model.Enums.Permission;
import com.donation.Oplus.Model.Enums.ROLE;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record EmployeeDtos() {
    public record CreateEmployeeRequest(
            @NotBlank(message = "First name is required")
            String firstName,
            @NotBlank(message = "Last name is required")
            String lastName,
            @NotBlank(message = "Email is required")
            @Email(message = "Invalid email format")
            String email,
            @NotBlank(message = "Phone is required")
            String phone,
            @NotBlank(message = "National ID is required")
            @Pattern(regexp = "\\d{14}", message = "National ID must be 14 digits")
            String nationalId,
            @NotBlank(message = "Password is required")
            @Size(min = 8, message = "Password must be at least 8 characters long")
            String password,
            @NotBlank(message = "Institution code is required")
            String institutionCode,
            @NotNull(message = "Role is required")
            ROLE role,
            Set<Permission> permissions
    ) {
    }

    public record UpdateEmployeeRequest(
            String fullName,
            @Email(message = "Invalid email format")
            String email,
            String phone,
            String institutionCode,
            ROLE role,
            Set<Permission> permissions,
            Boolean isActive
    ) {
    }

    public record EmployeeResponse(
            String employeeId,
            String employeeCode,
            String fullName,
            String email,
            String phone,
            String nationalId,
            String institutionId,
            ROLE role,
            Set<Permission> permissions) {
    }
}
