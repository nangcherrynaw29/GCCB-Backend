package be.kdg.gc2bbackend.messaging.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChatJpaRepository extends JpaRepository<ChatJpaEntity, Integer> {

    Optional<ChatJpaEntity> findByTravelPlanId(Integer travelPlanId);

    @Query("SELECT c FROM ChatJpaEntity c JOIN c.members m WHERE m.userId = :userId")
    List<ChatJpaEntity> findByMemberUserId(@Param("userId") Integer userId);

    @Query("SELECT c FROM ChatJpaEntity c WHERE c.status = 'ARCHIVED' AND c.deletionDate IS NOT NULL AND c.deletionDate < :now")
    List<ChatJpaEntity> findExpiredArchivedChats(@Param("now") LocalDateTime now);
}
