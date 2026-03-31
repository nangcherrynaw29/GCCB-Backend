package be.kdg.gc2bbackend.configuration;

import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.List;

@Component
@RequestScope
public class OAuth2CurrentUser implements CurrentUser {

    private static final Logger log = LoggerFactory.getLogger(OAuth2CurrentUser.class);

    private final UserQueryService userQueryService;
    private UserInfo cachedUserInfo;
    private OAuth2User cachedPrincipal;
    private boolean principalResolved = false;

    public OAuth2CurrentUser(UserQueryService userQueryService) {
        this.userQueryService = userQueryService;
    }

    private OAuth2User getPrincipal() {
        if (principalResolved) return cachedPrincipal;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        cachedPrincipal = (auth != null && auth.getPrincipal() instanceof OAuth2User user) ? user : null;
        principalResolved = true;
        return cachedPrincipal;
    }

    private UserInfo resolveUserInfo() {
        if (cachedUserInfo != null) return cachedUserInfo;
        OAuth2User principal = getPrincipal();
        if (principal == null) return null;

        String email = principal.getAttribute("preferred_username");
        if (email == null) email = principal.getAttribute("email");
        if (email == null) return null;

        cachedUserInfo = userQueryService.findByEmail(email).orElse(null);
        log.debug("Resolved user for email {}: {}", email, cachedUserInfo);
        return cachedUserInfo;
    }

    @Override
    public Integer getId() {
        UserInfo info = resolveUserInfo();
        return info != null ? info.id() : null;
    }

    @Override
    public String getEmail() {
        OAuth2User principal = getPrincipal();
        if (principal == null) return null;
        String email = principal.getAttribute("preferred_username");
        return email != null ? email : principal.getAttribute("email");
    }

    @Override
    public String getName() {
        OAuth2User principal = getPrincipal();
        return principal != null ? principal.getAttribute("name") : null;
    }

    @Override
    public Role getRole() {
        OAuth2User principal = getPrincipal();
        if (principal == null) return Role.STUDENT;
        List<String> roles = principal.getAttribute("roles");
        if (roles == null || roles.isEmpty()) return Role.STUDENT;
        if (roles.contains("SUPERADMIN")) return Role.SUPERADMIN;
        if (roles.contains("ADMIN")) return Role.ADMIN;
        return Role.STUDENT;
    }

    @Override
    public boolean isAuthenticated() {
        return getPrincipal() != null;
    }
}