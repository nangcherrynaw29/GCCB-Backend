package be.kdg.gc2bbackend.usermanagement.application;


import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import be.kdg.gc2bbackend.usermanagement.events.UserApprovedEvent;
import be.kdg.gc2bbackend.usermanagement.events.UserDeletedEvent;
import be.kdg.gc2bbackend.usermanagement.events.UserRejectedEvent;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AdminUserService {

    private final UserJpaRepository userJpaRepository;
    private final CurrentUser currentUser;
    private final ApplicationEventPublisher eventPublisher;

    public AdminUserService(UserJpaRepository userJpaRepository,
                            CurrentUser currentUser,
                            ApplicationEventPublisher eventPublisher) {
        this.userJpaRepository = userJpaRepository;
        this.currentUser = currentUser;
        this.eventPublisher = eventPublisher;
    }

    public List<UserJpaEntity> getAllUsers() {
        return userJpaRepository.findAll();
    }

    public UserJpaEntity getUserById(Integer id) {
        return userJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }


    public void deleteUser(Integer userId) {
        if (userId.equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot delete yourself");
        }

        UserJpaEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() == Role.SUPERADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot delete a superadmin");
        }

        userJpaRepository.delete(user);
        eventPublisher.publishEvent(new UserDeletedEvent(userId, currentUser.getId()));
    }


    public UserJpaEntity approveUser(Integer userId) {
        UserJpaEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        user.setStatus(UserStatus.APPROVED);
        user.setActive(true);

        UserJpaEntity saved = userJpaRepository.save(user);
        eventPublisher.publishEvent(new UserApprovedEvent(userId));
        return saved;
    }

    public UserJpaEntity rejectUser(Integer userId, String reason) {
        UserJpaEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        user.setStatus(UserStatus.REJECTED);
        user.setActive(false);

        UserJpaEntity saved = userJpaRepository.save(user);
        eventPublisher.publishEvent(new UserRejectedEvent(userId));
        return saved;
    }

    public UserJpaEntity banUser(Integer userId) {
        if (userId.equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot ban yourself");
        }

        UserJpaEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() == Role.SUPERADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot ban a superadmin");
        }

        user.setStatus(UserStatus.BANNED);
        user.setActive(false);

        return userJpaRepository.save(user);
    }

    public UserJpaEntity unbanUser(Integer userId) {
        UserJpaEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getStatus() != UserStatus.BANNED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not banned");
        }

        user.setStatus(UserStatus.APPROVED);
        user.setActive(true);

        return userJpaRepository.save(user);
    }
}
