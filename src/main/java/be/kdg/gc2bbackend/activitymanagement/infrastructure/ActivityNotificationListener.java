package be.kdg.gc2bbackend.activitymanagement.infrastructure;

import be.kdg.gc2bbackend.activitymanagement.events.*;
import be.kdg.gc2bbackend.shared.application.NotificationService;
import be.kdg.gc2bbackend.shared.application.ActivityQueryService;
import be.kdg.gc2bbackend.shared.application.TravelPlanQueryService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.Notification;
import be.kdg.gc2bbackend.shared.domain.TravelPlanMemberInfo;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class ActivityNotificationListener {

    private final SimpMessagingTemplate messaging;
    private final ActivityQueryService activityQueryService;
    private final TravelPlanQueryService travelPlanQueryService;
    private final UserQueryService userQueryService;
    private final NotificationService notificationService;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("EEE, MMM d 'at' HH:mm");

    public ActivityNotificationListener(SimpMessagingTemplate messaging,
                                        ActivityQueryService activityQueryService,
                                        TravelPlanQueryService travelPlanQueryService,
                                        UserQueryService userQueryService,
                                        NotificationService notificationService) {
        this.messaging = messaging;
        this.activityQueryService = activityQueryService;
        this.travelPlanQueryService = travelPlanQueryService;
        this.userQueryService = userQueryService;
        this.notificationService = notificationService;
    }

    @EventListener
    public void on(ActivityCreatedEvent e) {
        messaging.convertAndSend("/topic/activities", "UPDATED");
        messaging.convertAndSend("/topic/admin/activities", "UPDATED");

        if (e.institutionId() != null) {
            userQueryService.findAdminsByInstitutionId(e.institutionId())
                    .forEach(admin -> sendToUser(admin.id(), "NEW_ACTIVITY",
                            "A new activity has been submitted for review."));
        }
    }

    @EventListener
    public void on(ActivityApprovedEvent e) {
        messaging.convertAndSend("/topic/activities", "UPDATED");
        messaging.convertAndSend("/topic/admin/activities", "UPDATED");
        messaging.convertAndSend("/topic/activity/" + e.activityId(), "UPDATED");

        activityQueryService.findById(e.activityId()).ifPresent(activity ->
                sendToUser(activity.createdBy(), "ACTIVITY_APPROVED",
                        "Your activity '" + activity.title() + "' has been approved! 🎉")
        );
    }

    @EventListener
    public void on(ActivityRejectedEvent e) {
        messaging.convertAndSend("/topic/admin/activities", "UPDATED");
        messaging.convertAndSend("/topic/activity/" + e.activityId(), "UPDATED");

        activityQueryService.findById(e.activityId()).ifPresent(activity ->
                sendToUser(activity.createdBy(), "ACTIVITY_REJECTED",
                        "Your activity '" + activity.title() + "' was rejected.")
        );
    }

    @EventListener
    public void on(ActivityUpdatedEvent e) {
        messaging.convertAndSend("/topic/activities", "UPDATED");
        messaging.convertAndSend("/topic/admin/activities", "UPDATED");
        messaging.convertAndSend("/topic/activity/" + e.activityId(), "UPDATED");

        boolean locationChanged = !Objects.equals(e.oldLocation(), e.newLocation());
        boolean timeChanged = !Objects.equals(e.oldStartDateTime(), e.newStartDateTime());
        if (!locationChanged && !timeChanged) return;

        StringBuilder msg = new StringBuilder("Activity '" + e.activityTitle() + "' was updated: ");
        if (timeChanged) {
            msg.append("new time: ").append(e.newStartDateTime().format(FORMATTER));
        }
        if (locationChanged && timeChanged) msg.append(", ");
        if (locationChanged) {
            msg.append("new location: ").append(e.newLocation());
        }

        activityQueryService.findById(e.activityId()).ifPresent(activity -> {
            if (!activity.createdBy().equals(e.updatedBy())) {
                sendToUser(activity.createdBy(), "ACTIVITY_UPDATED", msg.toString());
            }
            notifyTravelPlanMembersExcluding(e.activityId(), "ACTIVITY_UPDATED",
                    msg.toString(), activity.createdBy(), e.updatedBy());
        });
    }

    @EventListener
    public void on(ActivityCompletedEvent e) {
        messaging.convertAndSend("/topic/activities", "UPDATED");
        messaging.convertAndSend("/topic/admin/activities", "UPDATED");
        messaging.convertAndSend("/topic/activity/" + e.activityId(), "UPDATED");
        messaging.convertAndSend("/topic/activity/" + e.activityId() + "/plans", "UPDATED");
    }

    @EventListener
    public void on(ActivityDeletedEvent e) {
        messaging.convertAndSend("/topic/activities", "UPDATED");
        messaging.convertAndSend("/topic/admin/activities", "UPDATED");
        messaging.convertAndSend("/topic/activity/" + e.activityId() + "/deleted", "DELETED");

        sendToUser(e.createdBy(), "ACTIVITY_CANCELLED",
                "Your activity '" + e.title() + "' has been deleted.");
    }

    private void notifyTravelPlanMembersExcluding(Integer activityId, String type,
                                                   String message, Integer... excludeUserIds) {
        Set<Integer> excluded = new HashSet<>(Arrays.asList(excludeUserIds));
        travelPlanQueryService.findActiveMembersByActivityId(activityId)
                .stream()
                .map(TravelPlanMemberInfo::userId)
                .filter(userId -> !excluded.contains(userId))
                .distinct()
                .forEach(userId -> sendToUser(userId, type, message));
    }

    private void sendToUser(Integer userId, String type, String message) {
        userQueryService.findById(userId).ifPresent(user -> {
            notificationService.save(userId, type, message);
            messaging.convertAndSendToUser(
                    user.email(),
                    "/queue/notifications",
                    new Notification(type, message)
            );
        });
    }
}
