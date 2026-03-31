package be.kdg.gc2bbackend.usermanagement.infrastructure;

import be.kdg.gc2bbackend.shared.domain.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Integer> {
    Optional<UserJpaEntity> findByEmail(String email);

    List<UserJpaEntity> findByStatus(UserStatus status);

    List<UserJpaEntity> findByInstitutionId(Integer institutionId);

    @Query("SELECT u FROM UserJpaEntity u WHERE u.institutionId = :institutionId AND (u.role = be.kdg.gc2bbackend.shared.domain.Role.ADMIN OR u.role = be.kdg.gc2bbackend.shared.domain.Role.SUPERADMIN)")
    List<UserJpaEntity> findAdminsByInstitutionId(@Param("institutionId") Integer institutionId);
}
