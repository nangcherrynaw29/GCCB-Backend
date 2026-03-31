package be.kdg.gc2bbackend.activitymanagement.infrastructure;

import be.kdg.gc2bbackend.activitymanagement.domain.Activity;
import org.springframework.stereotype.Component;

@Component
public class ActivityMapper {

    public Activity toDomain(ActivityJpaEntity entity) {
        Activity activity = new Activity(
                entity.getInstitutionId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getLocation(),
                entity.getActivityType(),
                entity.getStartDateTime(),
                entity.getEndDateTime(),
                entity.getCreatedBy()
                // We need the role here - you might need to fetch it or store it
                // For now, we'll set status separately
        );
        activity.setId(entity.getId());
        activity.setCreatedAt(entity.getCreatedAt());
        activity.setActive(entity.isActive());
        activity.setStatus(entity.getStatus());
        activity.setRejectionReason(entity.getRejectionReason());
        activity.setReviewedAt(entity.getReviewedAt());
        activity.setReviewedBy(entity.getReviewedBy());
        activity.setLocationLat(entity.getLocationLat());
        activity.setLocationLng(entity.getLocationLng());
        activity.setCustomType(entity.getCustomType());
        activity.setImageUrl(entity.getImageUrl());
        return activity;
    }

    public ActivityJpaEntity toEntity(Activity domain) {
        ActivityJpaEntity entity = new ActivityJpaEntity(
                domain.getInstitutionId(),
                domain.getTitle(),
                domain.getDescription(),
                domain.getLocation(),
                domain.getActivityType(),
                domain.getStartDateTime(),
                domain.getEndDateTime(),
                domain.getCreatedBy(),
                domain.getCreatedAt(),
                domain.isActive(),
                domain.getStatus()
        );
        entity.setLocationLat(domain.getLocationLat());
        entity.setLocationLng(domain.getLocationLng());
        entity.setCustomType(domain.getCustomType());
        return entity;
    }


}