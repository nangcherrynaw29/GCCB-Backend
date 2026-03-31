package be.kdg.gc2bbackend.usermanagement.api;

import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
public class AuthController {

    private final UserQueryService userQueryService;
    private final UserJpaRepository userJpaRepository; //for temporary solution
    public AuthController(UserQueryService userQueryService, UserJpaRepository userJpaRepository) {
        this.userQueryService = userQueryService;
        this.userJpaRepository = userJpaRepository;
    }

    @GetMapping("/api/user")
    public Map<String, Object> userInfo(@AuthenticationPrincipal OAuth2User user) {
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");

        String name = user.getAttribute("name");
        String email = user.getAttribute("preferred_username");
        if (email == null) email = user.getAttribute("email");

        UserInfo info = userQueryService.findByEmail(email).orElse(null);


        // Check if user has completed personal details

        boolean hasCompletedDetails = false;
        if (info != null) {
            var userEntity = userJpaRepository.findByEmail(email).orElse(null);
            if (userEntity != null) {
                // ADMIN and SUPERADMIN skip the form entirely
                if (userEntity.getRole() == Role.ADMIN || userEntity.getRole() == Role.SUPERADMIN) {
                    hasCompletedDetails = true;
                } else {
                    hasCompletedDetails = userEntity.getFirstName() != null &&
                            !userEntity.getFirstName().isEmpty() &&
                            userEntity.getLastName() != null &&
                            !userEntity.getLastName().isEmpty() &&
                            userEntity.getInstitutionId() != null;
                }
            }
        }

        return Map.of(
                "name", name,
                "email", email,
                "id", info != null ? info.id() : 0,
                "role", info != null ? info.role().name() : "",
                "status", info != null ? info.status().name() : "PENDING",
                "hasCompletedDetails", hasCompletedDetails
        );
    }
}
