package be.kdg.gc2bbackend.usermanagement.api;


import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;

import java.time.Instant;
import java.time.ZoneOffset;

public record AdminUserResponse(
        Integer id,
        String email,
        String firstName,
        String lastName,
        String fullName,
        Role role,
        UserStatus status,
        Integer institutionId,
        String institutionName,
        Instant createdAt,
        boolean active
) {
    public static AdminUserResponse from(UserJpaEntity user, String institutionName) {
        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getFirstName() + " " + user.getLastName(),
                user.getRole(),
                user.getStatus(),
                user.getInstitutionId(),
                institutionName,
                user.getCreatedAt().toInstant(ZoneOffset.UTC),
                user.isActive()
        );
    }


}
