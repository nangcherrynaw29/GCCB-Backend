package be.kdg.gc2bbackend.messaging.api;

import be.kdg.gc2bbackend.messaging.domain.ChatStatus;

import java.time.Instant;
import java.util.List;

public record ChatResponse(
        Integer id,
        Integer travelPlanId,
        String activityTitle,
        String transportMode,
        ChatStatus status,
        Instant createdAt,
        List<Integer> memberIds,
        String lastMessageContent,
        Instant lastMessageAt,
        Instant deletionDate
) {}
