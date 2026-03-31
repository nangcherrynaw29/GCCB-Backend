package be.kdg.gc2bbackend.activitymanagement.application;

import be.kdg.gc2bbackend.activitymanagement.domain.Activity;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityType;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityCreatedEvent;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityUpdatedEvent;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaEntity;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaRepository;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityMapper;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityCompletedEvent;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityDeletedEvent;
import be.kdg.gc2bbackend.shared.application.TravelPlanQueryService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ActivityService {

    private final ActivityJpaRepository activityJpaRepository;
    private final ActivityMapper activityMapper;
    private final CurrentUser currentUser;
    private final UserQueryService userQueryService;
    private final TravelPlanQueryService travelPlanQueryService;
    private final ApplicationEventPublisher eventPublisher;

    public ActivityService(ActivityJpaRepository activityJpaRepository,
                           ActivityMapper activityMapper,
                           CurrentUser currentUser,
                           UserQueryService userQueryService,
                           TravelPlanQueryService travelPlanQueryService,
                           ApplicationEventPublisher eventPublisher) {
        this.activityJpaRepository = activityJpaRepository;
        this.activityMapper = activityMapper;
        this.currentUser = currentUser;
        this.userQueryService = userQueryService;
        this.travelPlanQueryService = travelPlanQueryService;
        this.eventPublisher = eventPublisher;
    }

    public Activity create(String title, String description, String location,
                           Double locationLat, Double locationLng,
                           ActivityType activityType, String customType,
                           LocalDateTime startDateTime, LocalDateTime endDateTime) {
        Integer userId = currentUser.getId();
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is not registered in the system");
        }

        Integer institutionId = userQueryService.findById(userId)
                .map(UserInfo::institutionId)
                .orElse(null);

        Activity activity = new Activity(
                institutionId, title, description, location,
                activityType, startDateTime, endDateTime, userId
        );
        activity.setLocationLat(locationLat);
        activity.setLocationLng(locationLng);
        activity.setCustomType(activityType == ActivityType.OTHER ? customType : null);

        // Auto-approve if admin or superadmin (only needed for types that is PENDING)
        if ((currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.SUPERADMIN)
                && activity.getStatus() == ActivityStatus.PENDING) {
            activity.approve(userId);
        }

        Activity saved = activityMapper.toDomain(activityJpaRepository.save(activityMapper.toEntity(activity)));
        eventPublisher.publishEvent(new ActivityCreatedEvent(saved.getId(), institutionId));        return saved;
    }

    public Activity update(Integer id, String title, String description, String location,
                           Double locationLat, Double locationLng,
                           LocalDateTime startDateTime, LocalDateTime endDateTime) {
        ActivityJpaEntity entity = activityJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));

        Activity activity = activityMapper.toDomain(entity);

        if (currentUser.getRole() == Role.STUDENT && !activity.isOwnedBy(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Students can only modify their own activities");
        }

        // capture old values before update
        String oldLocation = activity.getLocation();
        LocalDateTime oldStartDateTime = activity.getStartDateTime();

        activity.updateDetails(title, description, location);
        activity.setLocationLat(locationLat);
        activity.setLocationLng(locationLng);
        activity.setStartDateTime(startDateTime);
        activity.setEndDateTime(endDateTime);

        entity.setTitle(activity.getTitle());
        entity.setDescription(activity.getDescription());
        entity.setLocation(activity.getLocation());
        entity.setLocationLat(locationLat);
        entity.setLocationLng(locationLng);
        entity.setStartDateTime(startDateTime);
        entity.setEndDateTime(endDateTime);
        activityJpaRepository.save(entity);

        eventPublisher.publishEvent(new ActivityUpdatedEvent(
                id, title, oldLocation, location, oldStartDateTime, startDateTime,
                currentUser.getId()
        ));
        return activity;
    }

    public Activity reactivate(Integer id, String title, String description, String location,
                               Double locationLat, Double locationLng,
                               LocalDateTime startDateTime, LocalDateTime endDateTime) {
        ActivityJpaEntity entity = activityJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));

        Activity activity = activityMapper.toDomain(entity);

        boolean isAdmin = currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.SUPERADMIN;
        boolean isCreator = activity.isOwnedBy(currentUser.getId());
        if (!isAdmin && !isCreator) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins or the activity creator can reactivate");
        }
        if (!startDateTime.isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date must be in the future");
        }
        if (!endDateTime.isAfter(startDateTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be after start date");
        }
        activity.updateDetails(title, description, location);
        activity.setLocationLat(locationLat);
        activity.setLocationLng(locationLng);
        activity.setStartDateTime(startDateTime);
        activity.setEndDateTime(endDateTime);
        activity.reactivate(currentUser.getId());

        entity.setTitle(activity.getTitle());
        entity.setDescription(activity.getDescription());
        entity.setLocation(activity.getLocation());
        entity.setLocationLat(locationLat);
        entity.setLocationLng(locationLng);
        entity.setStartDateTime(startDateTime);
        entity.setEndDateTime(endDateTime);
        entity.setStatus(ActivityStatus.APPROVED);
        entity.setReviewedAt(activity.getReviewedAt());
        entity.setReviewedBy(activity.getReviewedBy());
        activityJpaRepository.save(entity);
        return activity;
    }

    public Activity setImageUrl(Integer id, String imageUrl) {
        ActivityJpaEntity entity = activityJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));
        if (currentUser.getRole() == Role.STUDENT && !activityMapper.toDomain(entity).isOwnedBy(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only upload images for your own activities");
        }
        entity.setImageUrl(imageUrl);
        activityJpaRepository.save(entity);
        return activityMapper.toDomain(entity);
    }

    public void delete(Integer id) {
        ActivityJpaEntity entity = activityJpaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));

        Activity activity = activityMapper.toDomain(entity);

        if (currentUser.getRole() == Role.STUDENT && !activity.isOwnedBy(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Students can only delete their own activities");
        }

        activityJpaRepository.delete(entity);
        eventPublisher.publishEvent(new ActivityDeletedEvent(id, activity.getCreatedBy(), activity.getTitle()));
    }

    public Activity findById(Integer id) {
        return activityJpaRepository.findById(id)
                .map(activityMapper::toDomain)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));
    }

    public List<Activity> findAll() {
        return activityJpaRepository.findByStatus(ActivityStatus.APPROVED)
                .stream()
                .map(activityMapper::toDomain)
                .toList();
    }

    public String resolveCreatorName(Integer userId) {
        return userQueryService.findById(userId)
                .map(UserInfo::name)
                .orElse("Unknown");
    }

    public Map<Integer, String> resolveNames(Set<Integer> userIds) {
        return userQueryService.findAllByIds(userIds)
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().name()
                ));
    }

    public List<Activity> findMyActivities() {
        return activityJpaRepository.findByCreatedBy(currentUser.getId())
                .stream()
                .map(activityMapper::toDomain)
                .toList();
    }

    public List<Activity> findMyParticipatedActivities() {
        Integer userId = currentUser.getId();
        Set<Integer> activityIds = new HashSet<>();
        activityJpaRepository.findByCreatedBy(userId).stream()
                .map(ActivityJpaEntity::getId)
                .forEach(activityIds::add);
        activityIds.addAll(travelPlanQueryService.findActivityIdsByMemberUserId(userId));
        return activityJpaRepository.findAllById(activityIds).stream()
                .map(activityMapper::toDomain)
                .toList();
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void autoCompleteExpiredActivities() {
        List<ActivityJpaEntity> expired = activityJpaRepository
                .findByStatusAndEndDateTimeBefore(ActivityStatus.APPROVED, LocalDateTime.now(ZoneOffset.UTC));
        for (ActivityJpaEntity entity : expired) {
            Activity activity = activityMapper.toDomain(entity);
            activity.complete();
            entity.setStatus(ActivityStatus.COMPLETED);
            activityJpaRepository.save(entity);
            eventPublisher.publishEvent(new ActivityCompletedEvent(activity.getId()));
        }
    }
}