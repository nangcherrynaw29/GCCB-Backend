package be.kdg.gc2bbackend.activitymanagement.api;

import be.kdg.gc2bbackend.activitymanagement.domain.ActivityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateActivityRequest(
        @NotBlank String title,
        String description,
        String location,
        Double locationLat,
        Double locationLng,
        @NotNull ActivityType activityType,
        String customType,
        @NotNull Instant startDateTime,
        @NotNull Instant endDateTime
) {}
