package be.kdg.gc2bbackend.usermanagement.api;

import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record UpdateProfileRequest(
        @Pattern(regexp = "^[0-9+\\s\\-]*$", message = "Invalid phone number")
        String phoneNumber,
        String address,
        String major,
        Integer year,
        LocalDate birthdate
) {}
