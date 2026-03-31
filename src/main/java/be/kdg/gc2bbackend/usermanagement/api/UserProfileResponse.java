package be.kdg.gc2bbackend.usermanagement.api;

import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;

import java.time.LocalDate;

public record UserProfileResponse(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String address,
        Integer institutionId,
        String major,
        Integer year,
        LocalDate birthdate,
        String role,
        String status,
        String profilePictureUrl
) {
    public static UserProfileResponse from(UserJpaEntity user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getAddress(),
                user.getInstitutionId(),
                user.getMajor(),
                user.getYear(),
                user.getBirthdate(),
                user.getRole().name(),
                user.getStatus().name(),
                user.getProfilePictureUrl()
        );
    }
}


