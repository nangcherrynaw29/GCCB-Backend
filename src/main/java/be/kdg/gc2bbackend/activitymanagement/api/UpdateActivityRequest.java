package be.kdg.gc2bbackend.activitymanagement.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record UpdateActivityRequest(
        @NotBlank String title,
        String description,
        String location,
        Double locationLat,
        Double locationLng,
        @NotNull Instant startDateTime,
        @NotNull Instant endDateTime
) {}
