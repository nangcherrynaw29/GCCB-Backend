package be.kdg.gc2bbackend.usermanagement.api;


import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import be.kdg.gc2bbackend.usermanagement.events.UserRegistrationCompletedEvent;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import jakarta.validation.Valid;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final UserJpaRepository userJpaRepository;
    private final CurrentUser currentUser;
    private final ApplicationEventPublisher eventPublisher;


    public RegistrationController(UserJpaRepository userJpaRepository, CurrentUser currentUser, ApplicationEventPublisher eventPublisher) {
        this.userJpaRepository = userJpaRepository;
        this.currentUser = currentUser;
        this.eventPublisher = eventPublisher;
    }

    @PostMapping("/complete-registration")
    @ResponseStatus(HttpStatus.OK)
    public void completeRegistration(@Valid @RequestBody CompleteRegistrationRequest request) {
        Integer userId = currentUser.getId();
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        UserJpaEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Update user with personal details
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhoneNumber(request.phoneNumber());
        user.setAddress(request.address());
        user.setInstitutionId(request.institutionId());

        // Status remains PENDING until admin approves
        // Active remains false until approved
        user.setStatus(UserStatus.PENDING);
        user.setActive(false);

        userJpaRepository.save(user);

        eventPublisher.publishEvent(
                new UserRegistrationCompletedEvent(userId, request.institutionId()));
    }


}
