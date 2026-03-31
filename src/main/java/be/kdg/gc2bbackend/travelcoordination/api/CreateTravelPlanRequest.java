package be.kdg.gc2bbackend.travelcoordination.api;

import be.kdg.gc2bbackend.travelcoordination.domain.TransportMode;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateTravelPlanRequest(
        @NotNull Integer activityId,
        @NotNull TransportMode transportMode,
        @NotBlank String departureLocation,
        Double departureLat,
        Double departureLng,
        @NotNull Instant departureTime,
        @Min(0) int maxGroupSize,
        String notes,
        boolean costSharingEnabled
) {}
