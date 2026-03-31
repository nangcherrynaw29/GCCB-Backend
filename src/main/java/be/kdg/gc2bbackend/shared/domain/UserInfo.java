package be.kdg.gc2bbackend.shared.domain;

public record UserInfo(Integer id, String email, String name, Role role, Integer institutionId, UserStatus status,
                       String profilePictureUrl
) {}