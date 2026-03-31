package be.kdg.gc2bbackend.activitymanagement.api;

import be.kdg.gc2bbackend.activitymanagement.domain.Activity;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityType;

import java.time.Instant;
import java.time.ZoneOffset;

public record ActivityResponse(
        Integer id,
        Integer institutionId,
        String title,
        String description,
        String location,
        Double locationLat,
        Double locationLng,
        ActivityType activityType,
        String customType,
        Instant startDateTime,
        Instant endDateTime,
        Integer createdById,
        String createdByName,
        Instant createdAt,
        boolean active,
        ActivityStatus status,
        int travelPlanParticipantCount,
        String imageUrl
) {
    public static ActivityResponse from(Activity activity, String createdByName, int participantCount) {
        return new ActivityResponse(
                activity.getId(),
                activity.getInstitutionId(),
                activity.getTitle(),
                activity.getDescription(),
                activity.getLocation(),
                activity.getLocationLat(),
                activity.getLocationLng(),
                activity.getActivityType(),
                activity.getCustomType(),
                activity.getStartDateTime().toInstant(ZoneOffset.UTC),
                activity.getEndDateTime().toInstant(ZoneOffset.UTC),
                activity.getCreatedBy(),
                createdByName,
                activity.getCreatedAt().toInstant(ZoneOffset.UTC),
                activity.isActive(),
                activity.getStatus(),
                participantCount,
                activity.getImageUrl()
        );
    }
}
