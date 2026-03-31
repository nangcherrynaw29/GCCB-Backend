package be.kdg.gc2bbackend.usermanagement.api;

import jakarta.validation.constraints.NotNull;

public record CompleteRegistrationRequest(
        @NotNull String firstName,
        @NotNull String lastName,
        String phoneNumber,
        String address,
        @NotNull Integer institutionId,
        String studentId,
        String major,
        Integer year
) {}