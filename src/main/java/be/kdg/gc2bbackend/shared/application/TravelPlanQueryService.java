package be.kdg.gc2bbackend.shared.application;

import be.kdg.gc2bbackend.shared.domain.TravelPlanInfo;
import be.kdg.gc2bbackend.shared.domain.TravelPlanMemberInfo;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface TravelPlanQueryService {
    Optional<TravelPlanInfo> findById(Integer id);
    Map<Integer, TravelPlanInfo> findAllByIds(Set<Integer> ids);
    List<Integer> findActivityIdsByMemberUserId(Integer userId);
    Map<Integer, Integer> countParticipantsByActivityIds(Set<Integer> activityIds);
    List<TravelPlanMemberInfo> findActiveMembersByActivityId(Integer activityId);
    List<TravelPlanMemberInfo> findActiveMembersByTravelPlanId(Integer travelPlanId);
}
