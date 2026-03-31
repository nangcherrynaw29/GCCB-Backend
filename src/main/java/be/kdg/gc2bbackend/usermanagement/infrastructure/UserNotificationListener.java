package be.kdg.gc2bbackend.usermanagement.infrastructure;

import be.kdg.gc2bbackend.shared.application.NotificationService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.Notification;
import be.kdg.gc2bbackend.usermanagement.events.UserApprovedEvent;
import be.kdg.gc2bbackend.usermanagement.events.UserRegistrationCompletedEvent;
import be.kdg.gc2bbackend.usermanagement.events.UserRejectedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserNotificationListener {

    private final SimpMessagingTemplate messaging;
    private final UserQueryService userQueryService;
    private final NotificationService notificationService;

    public UserNotificationListener(SimpMessagingTemplate messaging,
                                    UserQueryService userQueryService,
                                    NotificationService notificationService) {
        this.messaging = messaging;
        this.userQueryService = userQueryService;
        this.notificationService = notificationService;
    }

    @EventListener
    public void on(UserRegistrationCompletedEvent e) {
        messaging.convertAndSend("/topic/admin/users", "UPDATED");

        if (e.institutionId() != null) {
            userQueryService.findAdminsByInstitutionId(e.institutionId())
                    .forEach(admin -> sendToUser(admin.id(), "NEW_USER",
                            "A new user has registered and is awaiting approval."));
        }
    }

    @EventListener
    public void on(UserApprovedEvent e) {
        messaging.convertAndSend("/topic/admin/users", "UPDATED");
    }

    @EventListener
    public void on(UserRejectedEvent e) {
        messaging.convertAndSend("/topic/admin/users", "UPDATED");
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
