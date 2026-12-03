package com.donation.Oplus.Model.Dtos;

import jakarta.validation.constraints.NotNull;

public record InstitutionDtos() {
    public record CreateInstitutionRequest(
            @NotNull(message = "Name is required")
            String name,
            @NotNull(message = "City is required")
            String city,
            @NotNull(message = "Address is required")
            String address
    ) {
    }
}
