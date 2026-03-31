package be.kdg.gc2bbackend.travelcoordination.application;

import be.kdg.gc2bbackend.shared.application.ActivityQueryService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.ActivityInfo;
import be.kdg.gc2bbackend.shared.domain.ActivityLocationInfo;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.travelcoordination.events.*;
import be.kdg.gc2bbackend.travelcoordination.domain.MembershipStatus;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlan;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanMember;
import be.kdg.gc2bbackend.travelcoordination.domain.TransportMode;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaEntity;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaRepository;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class TravelPlanService {

    private final TravelPlanJpaRepository travelPlanJpaRepository;
    private final TravelPlanMapper travelPlanMapper;
    private final CurrentUser currentUser;
    private final UserQueryService userQueryService;
    private final ActivityQueryService activityQueryService;
    private final ApplicationEventPublisher eventPublisher;

    public TravelPlanService(TravelPlanJpaRepository travelPlanJpaRepository,
                             TravelPlanMapper travelPlanMapper,
                             CurrentUser currentUser,
                             UserQueryService userQueryService,
                             ActivityQueryService activityQueryService,
                             ApplicationEventPublisher eventPublisher) {
        this.travelPlanJpaRepository = travelPlanJpaRepository;
        this.travelPlanMapper = travelPlanMapper;
        this.currentUser = currentUser;
        this.userQueryService = userQueryService;
        this.activityQueryService = activityQueryService;
        this.eventPublisher = eventPublisher;
    }

    public TravelPlan create(Integer activityId, TransportMode transportMode,
                             String departureLocation, Double departureLat, Double departureLng,
                             LocalDateTime departureTime, int maxGroupSize, String notes,
                             boolean costSharingEnabled) {
        Integer userId = currentUser.getId();
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is not registered in the system");
        }

        if (!activityQueryService.isApproved(activityId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot create a travel plan for an activity that has not been approved yet");
        }

        activityQueryService.findTimesById(activityId).ifPresent(times -> {
            if (LocalDateTime.now(java.time.ZoneOffset.UTC).isAfter(times.endDateTime())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot create a travel plan for an activity that has already ended");
            }
            if (departureTime.isAfter(times.startDateTime())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Departure time must be before the activity start time");
            }
        });

        TravelPlan plan = new TravelPlan(
                activityId, userId, transportMode,
                departureLocation, departureTime, maxGroupSize, notes
        );
        plan.setDepartureLat(departureLat);
        plan.setDepartureLng(departureLng);
        plan.setCostSharingEnabled(costSharingEnabled && transportMode == TransportMode.CAR);
        plan.addCreatorAsMember(userId);

        TravelPlanJpaEntity saved = travelPlanJpaRepository.save(travelPlanMapper.toEntity(plan));

        eventPublisher.publishEvent(new TravelPlanCreatedEvent(saved.getId(), userId));
        return travelPlanMapper.toDomain(saved);
    }

    public TravelPlan update(Integer id, String departureLocation, Double departureLat,
                             Double departureLng, LocalDateTime departureTime,
                             int maxGroupSize, String notes) {
        TravelPlanJpaEntity entity = travelPlanJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Travel plan not found"));

        TravelPlan plan = travelPlanMapper.toDomain(entity);

        if (currentUser.getRole() == Role.STUDENT && !plan.isOwnedBy(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Students can only modify their own travel plans");
        }

        // capture old values
        String oldDepartureLocation = plan.getDepartureLocation();
        LocalDateTime oldDepartureTime = plan.getDepartureTime();

        plan.updateDetails(departureLocation, departureTime, maxGroupSize, notes);
        plan.setDepartureLat(departureLat);
        plan.setDepartureLng(departureLng);

        travelPlanMapper.updateEntity(entity, plan);
        travelPlanJpaRepository.save(entity);

        eventPublisher.publishEvent(new TravelPlanUpdatedEvent(
                id, oldDepartureLocation, departureLocation,
                oldDepartureTime, departureTime,
                currentUser.getId()
        ));

        return plan;
    }

    public void delete(Integer id) {
        TravelPlanJpaEntity entity = travelPlanJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Travel plan not found"));

        TravelPlan plan = travelPlanMapper.toDomain(entity);

        if (currentUser.getRole() == Role.STUDENT && !plan.isOwnedBy(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Students can only delete their own travel plans");
        }

        String activityTitle = activityQueryService.findById(plan.getActivityId())
                .map(ActivityInfo::title).orElse("activity");

        List<Integer> memberIds = entity.getMembers().stream()
                .filter(m -> !"LEFT".equals(m.getStatus().name()))
                .map(m -> m.getUserId())
                .distinct()
                .toList();

        travelPlanJpaRepository.delete(entity);
        eventPublisher.publishEvent(new TravelPlanDeletedEvent(
                id, activityTitle, memberIds, currentUser.getId()));    }

    public TravelPlan join(Integer id) {
        TravelPlanJpaEntity entity = travelPlanJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Travel plan not found"));

        TravelPlan plan = travelPlanMapper.toDomain(entity);

        if (plan.isOwnedBy(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Creator is automatically a member of their own plan");
        }

        if (plan.isMember(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already a member of this plan");
        }

        TravelPlanMember newMember;
        try {
            newMember = plan.addMember(currentUser.getId());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }

        travelPlanMapper.addMemberToEntity(entity, newMember);

        travelPlanJpaRepository.save(entity);
        eventPublisher.publishEvent(new TravelPlanJoinedEvent(id, currentUser.getId()));
        return travelPlanMapper.toDomain(entity);
    }

    public TravelPlan leave(Integer id) {
        TravelPlanJpaEntity entity = travelPlanJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Travel plan not found"));

        TravelPlan plan = travelPlanMapper.toDomain(entity);

        if (plan.isOwnedBy(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Creator cannot leave their own plan");
        }

        try {
            plan.removeMember(currentUser.getId());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }

        travelPlanMapper.syncMemberStatus(entity, currentUser.getId(), MembershipStatus.LEFT);

        travelPlanJpaRepository.save(entity);
        eventPublisher.publishEvent(new TravelPlanLeftEvent(id, currentUser.getId()));
        return travelPlanMapper.toDomain(entity);
    }


    public List<TravelPlan> findByActivity(Integer activityId) {
        return travelPlanJpaRepository.findByActivityId(activityId)
                .stream()
                .map(travelPlanMapper::toDomain)
                .toList();
    }

    public List<TravelPlan> findAll() {
        return travelPlanJpaRepository.findAll()
                .stream()
                .map(travelPlanMapper::toDomain)
                .toList();
    }

    public TravelPlan findById(Integer id) {
        return travelPlanJpaRepository.findById(id)
                .map(travelPlanMapper::toDomain)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Travel plan not found"));
    }

    public Map<Integer, UserInfo> resolveUserInfos(Set<Integer> userIds) {
        return userQueryService.findAllByIds(userIds);
    }

    public Map<Integer, ActivityLocationInfo> resolveActivityLocationInfos(Set<Integer> activityIds) {
        return activityQueryService.findLocationInfosByIds(activityIds);
    }

    public List<TravelPlan> findJoinedByCurrentUser() {
        Integer userId = currentUser.getId();
        return travelPlanJpaRepository.findByMemberUserId(userId)
                .stream()
                .map(travelPlanMapper::toDomain)
                .toList();
    }


}