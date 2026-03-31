package be.kdg.gc2bbackend.travelcoordination.infrastructure;

import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface TravelPlanJpaRepository extends JpaRepository<TravelPlanJpaEntity, Integer> {
    List<TravelPlanJpaEntity> findByActivityId(Integer activityId);
    List<TravelPlanJpaEntity> findByStatus(TravelPlanStatus status);
    List<TravelPlanJpaEntity> findByCreatedBy(Integer userId);

    @Query(value = """
        SELECT tp.id AS id, a.title AS activityTitle, tp.transport_mode AS transportMode,
               tp.activity_id AS activityId, tp.created_by AS createdBy
        FROM travel_plans tp
        JOIN activities a ON tp.activity_id = a.id
        WHERE tp.id IN :ids
        """, nativeQuery = true)
    List<TravelPlanSummaryProjection> findSummariesByIds(@Param("ids") Set<Integer> ids);


    @Query("SELECT DISTINCT tp.activityId FROM TravelPlanJpaEntity tp JOIN tp.members m WHERE m.userId = :userId AND m.status <> be.kdg.gc2bbackend.travelcoordination.domain.MembershipStatus.LEFT")
    List<Integer> findActivityIdsByMemberUserId(@Param("userId") Integer userId);

    @Query(value = """
    SELECT tp.activity_id AS activityId, COUNT(m.id) AS participantCount
    FROM travel_plans tp
    JOIN travel_plan_members m ON m.travel_plan_id = tp.id
    WHERE tp.activity_id IN :activityIds
    AND m.status != 'LEFT'
    GROUP BY tp.activity_id
    """, nativeQuery = true)
    List<ActivityParticipantCountProjection> countParticipantsByActivityIds(
            @Param("activityIds") Set<Integer> activityIds);

    @Query("SELECT tp FROM TravelPlanJpaEntity tp JOIN tp.members m WHERE m.userId = :userId AND m.status <> be.kdg.gc2bbackend.travelcoordination.domain.MembershipStatus.LEFT")
    List<TravelPlanJpaEntity> findByMemberUserId(@Param("userId") Integer userId);
}
