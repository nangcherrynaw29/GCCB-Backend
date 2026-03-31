package be.kdg.gc2bbackend.travelcoordination.infrastructure;

import be.kdg.gc2bbackend.shared.application.NotificationService;
import be.kdg.gc2bbackend.shared.application.ActivityQueryService;
import be.kdg.gc2bbackend.shared.application.TravelPlanQueryService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.Notification;
import be.kdg.gc2bbackend.shared.domain.TravelPlanMemberInfo;
import be.kdg.gc2bbackend.travelcoordination.events.*;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Component
public class TravelPlanNotificationListener {

    private final SimpMessagingTemplate messaging;
    private final TravelPlanQueryService travelPlanQueryService;
    private final ActivityQueryService activityQueryService;
    private final UserQueryService userQueryService;
    private final NotificationService notificationService;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("EEE, MMM d 'at' HH:mm");

    public TravelPlanNotificationListener(SimpMessagingTemplate messaging,
                                          TravelPlanQueryService travelPlanQueryService,
                                          ActivityQueryService activityQueryService,
                                          UserQueryService userQueryService,
                                          NotificationService notificationService) {
        this.messaging = messaging;
        this.travelPlanQueryService = travelPlanQueryService;
        this.activityQueryService = activityQueryService;
        this.userQueryService = userQueryService;
        this.notificationService = notificationService;
    }

    @EventListener
    public void on(TravelPlanCreatedEvent e) {
        travelPlanQueryService.findById(e.travelPlanId()).ifPresent(plan ->
                messaging.convertAndSend("/topic/activity/" + plan.activityId() + "/plans", "UPDATED")
        );
    }

    @EventListener
    public void on(TravelPlanJoinedEvent e) {
        travelPlanQueryService.findById(e.travelPlanId()).ifPresent(plan -> {
            messaging.convertAndSend("/topic/activity/" + plan.activityId() + "/plans", "UPDATED");
            messaging.convertAndSend("/topic/travelplan/" + e.travelPlanId(), "UPDATED");

            activityQueryService.findById(plan.activityId()).ifPresent(activity ->
                    sendToUser(plan.createdBy(), "TRAVEL_PLAN_JOINED",
                            "Someone joined your travel plan for '" + activity.title() + "'.")
            );
        });
    }

    @EventListener
    public void on(TravelPlanLeftEvent e) {
        travelPlanQueryService.findById(e.travelPlanId()).ifPresent(plan -> {
            messaging.convertAndSend("/topic/activity/" + plan.activityId() + "/plans", "UPDATED");
            messaging.convertAndSend("/topic/travelplan/" + e.travelPlanId(), "UPDATED");

            activityQueryService.findById(plan.activityId()).ifPresent(activity ->
                    sendToUser(plan.createdBy(), "TRAVEL_PLAN_LEFT",
                            "Someone left your travel plan for '" + activity.title() + "'.")
            );
        });
    }

    @EventListener
    public void on(TravelPlanUpdatedEvent e) {
        travelPlanQueryService.findById(e.travelPlanId()).ifPresent(plan -> {
            messaging.convertAndSend("/topic/activity/" + plan.activityId() + "/plans", "UPDATED");
            messaging.convertAndSend("/topic/travelplan/" + e.travelPlanId(), "UPDATED");

            boolean locationChanged = !Objects.equals(e.oldDepartureLocation(), e.newDepartureLocation());
            boolean timeChanged = !Objects.equals(e.oldDepartureTime(), e.newDepartureTime());
            if (!locationChanged && !timeChanged) return;

            StringBuilder msg = new StringBuilder("Your travel plan");
            activityQueryService.findById(plan.activityId()).ifPresent(activity ->
                    msg.append(" for '").append(activity.title()).append("'")
            );
            msg.append(" was updated: ");
            if (timeChanged) {
                msg.append("new departure: ").append(e.newDepartureTime().format(FORMATTER));
            }
            if (locationChanged && timeChanged) msg.append(", ");
            if (locationChanged) {
                msg.append("new location: ").append(e.newDepartureLocation());
            }

            travelPlanQueryService.findActiveMembersByTravelPlanId(e.travelPlanId())
                    .stream()
                    .map(TravelPlanMemberInfo::userId)
                    .filter(userId -> !userId.equals(e.updatedBy()))
                    .distinct()
                    .forEach(userId -> sendToUser(userId, "TRAVEL_PLAN_UPDATED", msg.toString()));
        });
    }

    @EventListener
    public void on(TravelPlanCompletedEvent e) {
        travelPlanQueryService.findById(e.travelPlanId()).ifPresent(plan -> {
            messaging.convertAndSend("/topic/activity/" + plan.activityId() + "/plans", "UPDATED");
            messaging.convertAndSend("/topic/travelplan/" + e.travelPlanId(), "UPDATED");
        });
    }

    @EventListener
    public void on(TravelPlanDeletedEvent e) {
        messaging.convertAndSend("/topic/travelplan/" + e.travelPlanId(), "DELETED");

        e.memberUserIds().stream()
                .filter(userId -> !userId.equals(e.deletedBy()))
                .forEach(userId -> sendToUser(userId, "TRAVEL_PLAN_DELETED",
                        "A travel plan for '" + e.activityTitle() + "' has been deleted."));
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
