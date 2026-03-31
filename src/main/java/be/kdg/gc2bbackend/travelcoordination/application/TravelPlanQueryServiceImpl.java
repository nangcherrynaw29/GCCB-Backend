package be.kdg.gc2bbackend.travelcoordination.application;

import be.kdg.gc2bbackend.shared.application.TravelPlanQueryService;
import be.kdg.gc2bbackend.shared.domain.TravelPlanInfo;
import be.kdg.gc2bbackend.shared.domain.TravelPlanMemberInfo;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.ActivityParticipantCountProjection;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaRepository;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanSummaryProjection;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TravelPlanQueryServiceImpl implements TravelPlanQueryService {

    private final TravelPlanJpaRepository repository;

    public TravelPlanQueryServiceImpl(TravelPlanJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<TravelPlanInfo> findById(Integer id) {
        return repository.findSummariesByIds(Set.of(id)).stream().findFirst().map(this::toInfo);
    }

    @Override
    public Map<Integer, TravelPlanInfo> findAllByIds(Set<Integer> ids) {
        if (ids.isEmpty()) return Map.of();
        return repository.findSummariesByIds(ids).stream().collect(Collectors.toMap(TravelPlanSummaryProjection::getId, this::toInfo));
    }

    @Override
    public List<Integer> findActivityIdsByMemberUserId(Integer userId) {
        return repository.findActivityIdsByMemberUserId(userId);
    }

    private TravelPlanInfo toInfo(TravelPlanSummaryProjection p) {
        return new TravelPlanInfo(p.getId(), p.getActivityId(), p.getActivityTitle(), p.getTransportMode(), p.getCreatedBy());
    }

    @Override
    public Map<Integer, Integer> countParticipantsByActivityIds(Set<Integer> activityIds) {
        if (activityIds.isEmpty()) return Map.of();
        return repository.countParticipantsByActivityIds(activityIds).stream().collect(Collectors.toMap(ActivityParticipantCountProjection::getActivityId, ActivityParticipantCountProjection::getParticipantCount));
    }

    @Override
    public List<TravelPlanMemberInfo> findActiveMembersByActivityId(Integer activityId) {
        return repository.findByActivityId(activityId).stream().flatMap(plan -> plan.getMembers().stream()).filter(m -> !"LEFT".equals(m.getStatus().name())).map(m -> new TravelPlanMemberInfo(m.getUserId(), m.getStatus().name())).distinct().toList();
    }

    @Override
    public List<TravelPlanMemberInfo> findActiveMembersByTravelPlanId(Integer travelPlanId) {
        return repository.findById(travelPlanId).map(plan -> plan.getMembers().stream().filter(m -> !"LEFT".equals(m.getStatus().name())).map(m -> new TravelPlanMemberInfo(m.getUserId(), m.getStatus().name())).toList()).orElse(List.of());
    }
}
