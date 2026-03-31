package be.kdg.gc2bbackend.notification.application;

import be.kdg.gc2bbackend.notification.infrastructure.NotificationJpaEntity;
import be.kdg.gc2bbackend.notification.infrastructure.NotificationJpaRepository;
import be.kdg.gc2bbackend.shared.application.NotificationService;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationJpaRepository notificationJpaRepository;
    private final CurrentUser currentUser;

    public NotificationServiceImpl(NotificationJpaRepository notificationJpaRepository,
                                   CurrentUser currentUser) {
        this.notificationJpaRepository = notificationJpaRepository;
        this.currentUser = currentUser;
    }

    @Override
    public void save(Integer userId, String type, String message) {
        notificationJpaRepository.save(new NotificationJpaEntity(userId, type, message));
    }

    public List<NotificationJpaEntity> getMyNotifications() {
        return notificationJpaRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
    }

    public long getUnreadCount() {
        return notificationJpaRepository.countByUserIdAndReadFalse(currentUser.getId());
    }

    public void markAsRead(Integer id) {
        NotificationJpaEntity entity = notificationJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!entity.getUserId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        entity.setRead(true);
        notificationJpaRepository.save(entity);
    }

    public void markAllAsRead() {
        notificationJpaRepository.markAllAsReadForUser(currentUser.getId());
    }
}
