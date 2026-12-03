package com.donation.Oplus.Model.Dtos;

import com.donation.Oplus.Model.Enums.Permission;
import com.donation.Oplus.Model.Enums.ROLE;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record EmployeeDtos() {
    public record CreateEmployeeRequest(
            @NotNull(message = "First name is required")
            String firstName,
            @NotNull(message = "Last name is required")
            String lastName,
            @Email(message = "Email is required")
            String email,
            @NotNull(message = "Phone is required")
            String phone,
            @NotNull(message = "National ID is required")
            @Pattern(regexp = "\\d{14}", message = "National ID must be 14 digits")
            String nationalId,
            @NotNull(message = "Password is required")
            @Size(min = 8, message = "Password must be at least 8 characters long")
            String password,
            @NotNull(message = "Institution code is required")
            String institutionCode,
            @NotNull(message = "Role is required")
            ROLE role,
            Set<Permission> permissions
    ) {
    }

    public record UpdateEmployeeRequest(
            String firstName,
            String lastName,
            @Email(message = "Email is required")
            String email,
            String phone,
            String institutionCode,
            ROLE role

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
