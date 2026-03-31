package be.kdg.gc2bbackend.travelcoordination.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record UpdateTravelPlanRequest(
        @NotBlank String departureLocation,
        Double departureLat,
        Double departureLng,
        @NotNull Instant departureTime,
        @Min(0) int maxGroupSize,
        String notes
) {}
