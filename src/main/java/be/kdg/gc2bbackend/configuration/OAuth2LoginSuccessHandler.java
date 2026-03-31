package be.kdg.gc2bbackend.configuration;

import be.kdg.gc2bbackend.shared.application.UserProvisioningService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2LoginSuccessHandler.class);

    private final UserProvisioningService userProvisioningService;
    private final UserQueryService userQueryService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public OAuth2LoginSuccessHandler(UserProvisioningService userProvisioningService,
                                     UserQueryService userQueryService) {
        this.userProvisioningService = userProvisioningService;
        this.userQueryService = userQueryService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("preferred_username");
        if (email == null) {
            email = oAuth2User.getAttribute("email");
        }

        String name = oAuth2User.getAttribute("name");
        List<String> roles = oAuth2User.getAttribute("roles");

        String firstName = parseFirstName(name);
        String lastName = parseLastName(name);

        // This creates the user in the database if they don't exist
        userProvisioningService.provisionUser(email, firstName, lastName, roles);

        // NOW CHECK if user has completed personal details
        UserInfo userInfo = userQueryService.findByEmail(email).orElse(null);

        if (userInfo != null) {
            if (userInfo.role() == Role.ADMIN || userInfo.role() == Role.SUPERADMIN) {
                log.debug("ADMIN/SUPERADMIN login for {} - redirecting to admin", email);
                response.sendRedirect(frontendUrl + "/admin");
                return;
            }

            if (userInfo.status() == UserStatus.APPROVED) {
                log.debug("User {} approved - redirecting to activities", email);
                response.sendRedirect(frontendUrl + "/activity");
                return;
            }

            if (userInfo.status() == UserStatus.PENDING) {
                boolean hasCompletedDetails = !firstName.isBlank() &&
                        !lastName.isBlank() &&
                        userInfo.institutionId() != null;
                if (!hasCompletedDetails) {
                    log.debug("User {} needs personal details - redirecting to form", email);
                    response.sendRedirect(frontendUrl + "/personal-details");
                    return;
                }
                log.debug("User {} pending approval - redirecting to login with message", email);
                response.sendRedirect(frontendUrl + "/login?message=pending_approval");
                return;
            }
        }

        // Default fallback
        response.sendRedirect(frontendUrl + "/login");
    }

    private String parseFirstName(String fullName) {
        if (fullName == null || !fullName.contains(" ")) return fullName != null ? fullName : "";
        return fullName.substring(0, fullName.lastIndexOf(" "));
    }

    private String parseLastName(String fullName) {
        if (fullName == null || !fullName.contains(" ")) return "";
        return fullName.substring(fullName.lastIndexOf(" ") + 1);
    }
}