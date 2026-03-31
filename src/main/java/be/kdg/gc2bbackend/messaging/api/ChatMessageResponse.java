package be.kdg.gc2bbackend.messaging.api;

import java.time.Instant;

public record ChatMessageResponse(
        Integer id,
        Integer chatId,
        Integer senderId,
        String senderName,
        String content,
        Instant sentAt,
        boolean deleted
) {}
