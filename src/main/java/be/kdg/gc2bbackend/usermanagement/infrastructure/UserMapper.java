package be.kdg.gc2bbackend.usermanagement.infrastructure;

import be.kdg.gc2bbackend.shared.domain.UserInfo;
import be.kdg.gc2bbackend.usermanagement.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toDomain(UserJpaEntity entity) {
        return new User(
                entity.getId(),
                entity.getEmail(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getRole(),
                entity.getInstitutionId(),
                entity.getAddress(),
                entity.getPhoneNumber(),
                entity.getCreatedAt(),
                entity.isActive()
        );
    }

    public UserJpaEntity toEntity(User domain) {
        return new UserJpaEntity(
                domain.getEmail(),
                domain.getFirstName(),
                domain.getLastName(),
                domain.getRole(),
                domain.getInstitutionId(),
                domain.getAddress(),
                domain.getPhoneNumber(),
                domain.getCreatedAt(),
                domain.isActive()
        );
    }

    public UserInfo toInfo(UserJpaEntity entity) {
        String firstName = entity.getFirstName() != null ? entity.getFirstName() : "";
        String lastName = entity.getLastName() != null ? entity.getLastName() : "";
        String name = (firstName + " " + lastName).trim();
        if (name.isEmpty()) name = entity.getEmail(); // fallback to email

        return new UserInfo(
                entity.getId(),
                entity.getEmail(),
                name,
                entity.getRole(),
                entity.getInstitutionId(),
                entity.getStatus(),
                entity.getProfilePictureUrl()
        );

    }
}