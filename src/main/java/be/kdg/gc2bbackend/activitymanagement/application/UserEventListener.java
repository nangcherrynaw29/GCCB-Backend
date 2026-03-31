package be.kdg.gc2bbackend.activitymanagement.application;

import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaRepository;
import be.kdg.gc2bbackend.usermanagement.events.UserDeletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class UserEventListener {

    private final ActivityJpaRepository activityJpaRepository;

    public UserEventListener(ActivityJpaRepository activityJpaRepository) {
        this.activityJpaRepository = activityJpaRepository;
    }

    @EventListener
    void on(UserDeletedEvent e) {
        activityJpaRepository.findByCreatedByAndStatus(e.userId(), ActivityStatus.PENDING)
                .forEach(activity -> {
                    activity.setStatus(ActivityStatus.REJECTED);
                    activity.setRejectionReason("User account was deleted");
                    activity.setReviewedAt(LocalDateTime.now());
                    activity.setReviewedBy(e.deletedBy());
                });
    }
}