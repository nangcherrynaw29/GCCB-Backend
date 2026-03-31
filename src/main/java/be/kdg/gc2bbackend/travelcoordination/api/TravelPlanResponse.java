package be.kdg.gc2bbackend.travelcoordination.api;

import be.kdg.gc2bbackend.travelcoordination.domain.TransportMode;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlan;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanStatus;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

public record TravelPlanResponse(
        Integer id,
        Integer activityId,
        String activityName,
        String createdByName,
        String creatorPictureUrl,
        TransportMode transportMode,
        String departureLocation,
        Double departureLat,
        Double departureLng,
        String activityLocation,
        Double activityLat,
        Double activityLng,
        Instant departureTime,
        int maxGroupSize,
        int currentMemberCount,
        boolean full,
        String notes,
        boolean costSharingEnabled,
        TravelPlanStatus status,
        Instant createdAt,
        List<TravelPlanMemberResponse> members
) {
    public static TravelPlanResponse from(TravelPlan plan, String createdByName, String creatorPictureUrl,
                                          String activityName, String activityLocation,
                                          Double activityLat, Double activityLng,
                                          List<TravelPlanMemberResponse> members) {
        return new TravelPlanResponse(
                plan.getId(),
                plan.getActivityId(),
                activityName,
                createdByName,
                creatorPictureUrl,
                plan.getTransportMode(),
                plan.getDepartureLocation(),
                plan.getDepartureLat(),
                plan.getDepartureLng(),
                activityLocation,
                activityLat,
                activityLng,
                plan.getDepartureTime().toInstant(ZoneOffset.UTC),
                plan.getMaxGroupSize(),
                plan.getActiveMemberCount(),
                plan.isFull(),
                plan.getNotes(),
                plan.isCostSharingEnabled(),
                plan.getStatus(),
                plan.getCreatedAt().toInstant(ZoneOffset.UTC),
                members
        );
    }
}
