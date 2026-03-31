package be.kdg.gc2bbackend.notification.api;


import be.kdg.gc2bbackend.notification.infrastructure.NotificationJpaEntity;
import java.time.LocalDateTime;

public record NotificationResponse(
        Integer id,
        String type,
        String message,
        boolean read,
        LocalDateTime createdAt
) {
    public static NotificationResponse from(NotificationJpaEntity entity) {
        return new NotificationResponse(
                entity.getId(),
                entity.getType(),
                entity.getMessage(),
                entity.isRead(),
                entity.getCreatedAt()
        );
    }
}