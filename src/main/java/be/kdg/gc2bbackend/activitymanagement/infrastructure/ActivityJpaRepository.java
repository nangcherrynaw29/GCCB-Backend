package be.kdg.gc2bbackend.activitymanagement.infrastructure;

import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ActivityJpaRepository extends JpaRepository<ActivityJpaEntity, Integer> {
    List<ActivityJpaEntity> findByStatus(ActivityStatus status);

    List<ActivityJpaEntity> findByStatusAndInstitutionId(ActivityStatus activityStatus, Integer adminInstitutionId);

    List<ActivityJpaEntity> findByCreatedByAndStatus(Integer userId, ActivityStatus activityStatus);

    List<ActivityJpaEntity> findByInstitutionId(Integer adminInstitutionId);

    List<ActivityJpaEntity> findByStatusAndEndDateTimeBefore(ActivityStatus status, LocalDateTime cutoff);

    List<ActivityJpaEntity> findByCreatedBy(Integer createdBy);
}