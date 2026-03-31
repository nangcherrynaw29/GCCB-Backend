package be.kdg.gc2bbackend.travelcoordination.events;

import java.time.LocalDateTime;

public record TravelPlanUpdatedEvent(
        Integer travelPlanId,
        String oldDepartureLocation,
        String newDepartureLocation,
        LocalDateTime oldDepartureTime,
        LocalDateTime newDepartureTime,
        Integer updatedBy
) {}