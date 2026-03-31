package be.kdg.gc2bbackend.activitymanagement.application;

import be.kdg.gc2bbackend.activitymanagement.domain.Activity;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityApprovedEvent;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityRejectedEvent;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaEntity;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaRepository;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityMapper;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AdminActivityService {

    private final ActivityJpaRepository activityJpaRepository;
    private final ActivityMapper activityMapper;
    private final CurrentUser currentUser;
    private final UserQueryService userQueryService;
    private final ApplicationEventPublisher eventPublisher;

    public AdminActivityService(ActivityJpaRepository activityJpaRepository,
                                ActivityMapper activityMapper,
                                CurrentUser currentUser,
                                UserQueryService userQueryService,
                                ApplicationEventPublisher eventPublisher) {
        this.activityJpaRepository = activityJpaRepository;
        this.activityMapper = activityMapper;
        this.currentUser = currentUser;
        this.userQueryService = userQueryService;
        this.eventPublisher = eventPublisher;
    }

    public List<Activity> getPendingActivity() {
        Integer adminInstitutionId = getAdminInstitutionId();

        return activityJpaRepository.findByInstitutionId(adminInstitutionId)
                .stream()
                .map(activityMapper::toDomain)
                .toList();
    }
    public List<Activity> getAllActivities() {
        return activityJpaRepository.findAll()
                .stream()
                .map(activityMapper::toDomain)
                .toList();
    }

    public List<Activity> getCompletedActivities() {
        return activityJpaRepository.findByStatus(ActivityStatus.COMPLETED)
                .stream()
                .map(activityMapper::toDomain)
                .toList();
    }

    public Activity approveActivity(Integer eventId) {
        ActivityJpaEntity entity = activityJpaRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        // Check if Activity belongs to admin's institution
        checkInstitutionAccess(entity.getInstitutionId());

        Activity activity = activityMapper.toDomain(entity);

        if (activity.getStatus() != ActivityStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending events can be approved");
        }

        activity.approve(currentUser.getId());

        entity.setStatus(activity.getStatus());
        entity.setReviewedAt(activity.getReviewedAt());
        entity.setReviewedBy(activity.getReviewedBy());

        activityJpaRepository.save(entity);

        // TODO: Send notification to  creator

        eventPublisher.publishEvent(new ActivityApprovedEvent(eventId));
        return activity;
    }

    public Activity rejectEvent(Integer eventId, String reason) {
        ActivityJpaEntity entity = activityJpaRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        // Check if Activity belongs to admin's institution
        checkInstitutionAccess(entity.getInstitutionId());

        Activity activity = activityMapper.toDomain(entity);

        if (activity.getStatus() != ActivityStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending events can be rejected");
        }

        activity.reject(currentUser.getId(), reason);

        entity.setStatus(activity.getStatus());
        entity.setRejectionReason(activity.getRejectionReason());
        entity.setReviewedAt(activity.getReviewedAt());
        entity.setReviewedBy(activity.getReviewedBy());

        activityJpaRepository.save(entity);

        // TODO: Send notification to Activity creator

        eventPublisher.publishEvent(new ActivityRejectedEvent(eventId));
        return activity;
    }

    private Integer getAdminInstitutionId() {
        return userQueryService.findById(currentUser.getId())
                .map(UserInfo::institutionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin has no institution"));
    }

    private void checkInstitutionAccess(Integer eventInstitutionId) {
        Integer adminInstitutionId = getAdminInstitutionId();
        if (!adminInstitutionId.equals(eventInstitutionId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot access events from other institutions");
        }
    }
}