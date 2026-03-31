package be.kdg.gc2bbackend.shared.application;

import be.kdg.gc2bbackend.shared.domain.ActivityInfo;
import be.kdg.gc2bbackend.shared.domain.ActivityLocationInfo;
import be.kdg.gc2bbackend.shared.domain.ActivityTimeInfo;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface ActivityQueryService {
    Map<Integer, ActivityLocationInfo> findLocationInfosByIds(Set<Integer> activityIds);
    Optional<ActivityTimeInfo> findTimesById(Integer activityId);
    boolean isApproved(Integer activityId);
    Optional<ActivityInfo> findById(Integer activityId);
}