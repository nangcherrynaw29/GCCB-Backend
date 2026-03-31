package be.kdg.gc2bbackend.activitymanagement.application;

import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaEntity;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaRepository;
import be.kdg.gc2bbackend.shared.application.ActivityQueryService;
import be.kdg.gc2bbackend.shared.domain.ActivityInfo;
import be.kdg.gc2bbackend.shared.domain.ActivityLocationInfo;
import be.kdg.gc2bbackend.shared.domain.ActivityTimeInfo;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ActivityQueryServiceImpl implements ActivityQueryService {

    private final ActivityJpaRepository activityJpaRepository;

    public ActivityQueryServiceImpl(ActivityJpaRepository activityJpaRepository) {
        this.activityJpaRepository = activityJpaRepository;
    }

    @Override
    public Map<Integer, ActivityLocationInfo> findLocationInfosByIds(Set<Integer> activityIds) {
        return activityJpaRepository.findAllById(activityIds).stream()
                .collect(Collectors.toMap(
                        ActivityJpaEntity::getId,
                        e -> new ActivityLocationInfo(e.getTitle(), e.getLocation(), e.getLocationLat(), e.getLocationLng())
                ));
    }

    @Override
    public Optional<ActivityTimeInfo> findTimesById(Integer activityId) {
        return activityJpaRepository.findById(activityId)
                .map(e -> new ActivityTimeInfo(e.getStartDateTime(), e.getEndDateTime()));
    }

    @Override
    public boolean isApproved(Integer activityId) {
        return activityJpaRepository.findById(activityId)
                .map(e -> e.getStatus() == ActivityStatus.APPROVED)
                .orElse(false);
    }

    @Override
    public Optional<ActivityInfo> findById(Integer activityId) {
        return activityJpaRepository.findById(activityId)
                .map(e -> new ActivityInfo(e.getId(), e.getTitle(), e.getCreatedBy()));
    }
}