package be.kdg.gc2bbackend.activitymanagement.events;

import java.time.LocalDateTime;

public record ActivityUpdatedEvent(
        Integer activityId,
        String activityTitle,
        String oldLocation,
        String newLocation,
        LocalDateTime oldStartDateTime,
        LocalDateTime newStartDateTime,
        Integer updatedBy
) {}