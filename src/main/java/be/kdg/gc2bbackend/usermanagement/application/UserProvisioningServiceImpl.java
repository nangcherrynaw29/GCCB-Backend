package be.kdg.gc2bbackend.usermanagement.application;

import be.kdg.gc2bbackend.shared.application.UserProvisioningService;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import be.kdg.gc2bbackend.usermanagement.events.UserRegisteredEvent;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class UserProvisioningServiceImpl implements UserProvisioningService {

    private final UserJpaRepository userJpaRepository;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;

    public UserProvisioningServiceImpl(UserJpaRepository userJpaRepository,
                                       UserMapper userMapper,
                                       ApplicationEventPublisher eventPublisher) {
        this.userJpaRepository = userJpaRepository;
        this.userMapper = userMapper;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void provisionUser(String email, String firstName, String lastName, List<String> roles) {
        userJpaRepository.findByEmail(email)
                .ifPresentOrElse(
                        entity -> updateIfNeeded(entity, firstName, lastName, resolveRole(roles)),
                        () -> createUser(email, firstName, lastName, resolveRole(roles))
                );
    }

    private void updateIfNeeded(UserJpaEntity entity, String firstName, String lastName, Role role) {
        boolean changed = false;

        if (entity.getInstitutionId() == null) {
            if (!firstName.equals(entity.getFirstName())) {
                entity.setFirstName(firstName);
                changed = true;
            }
            if (!lastName.equals(entity.getLastName())) {
                entity.setLastName(lastName);
                changed = true;
            }
        }

        if (entity.getRole() != role) {
            entity.setRole(role);
            changed = true;
        }

        if (changed) userJpaRepository.save(entity);
    }

    private void createUser(String email, String firstName, String lastName, Role role) {
        UserJpaEntity entity = new UserJpaEntity(
                email, firstName, lastName, role,
                null, null, null,
                LocalDateTime.now(), true
        );

        if (role == Role.ADMIN || role == Role.SUPERADMIN) {
            entity.setStatus(UserStatus.APPROVED);
            entity.setActive(true);
        } else {
            entity.setStatus(UserStatus.PENDING);
            entity.setActive(false);
        }

        UserJpaEntity saved = userJpaRepository.save(entity); // save FIRST
        eventPublisher.publishEvent(new UserRegisteredEvent(saved.getId(),saved.getInstitutionId())); // then publish with real ID
    }

    private Role resolveRole(List<String> roles) {
        if (roles == null || roles.isEmpty()) return Role.STUDENT;
        if (roles.contains("SUPERADMIN")) return Role.SUPERADMIN;
        if (roles.contains("ADMIN")) return Role.ADMIN;
        return Role.STUDENT;
    }
}