package be.kdg.gc2bbackend.travelcoordination.events;

import java.util.List;

public record TravelPlanDeletedEvent(
        Integer travelPlanId,
        String activityTitle,
        List<Integer> memberUserIds,
        Integer deletedBy
) {}