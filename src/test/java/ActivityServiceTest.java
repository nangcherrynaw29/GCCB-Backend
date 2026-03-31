import be.kdg.gc2bbackend.activitymanagement.application.ActivityService;
import be.kdg.gc2bbackend.activitymanagement.domain.Activity;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityType;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityCreatedEvent;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityDeletedEvent;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityUpdatedEvent;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaEntity;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaRepository;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityMapper;
import be.kdg.gc2bbackend.shared.application.TravelPlanQueryService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock private ActivityJpaRepository activityJpaRepository;
    @Mock private ActivityMapper activityMapper;
    @Mock private CurrentUser currentUser;
    @Mock private UserQueryService userQueryService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ActivityService activityService;

    private ActivityJpaEntity activityEntity;
    private Activity activity;

    private final Integer userId = 1;
    private final Integer institutionId = 1;
    private final LocalDateTime future = LocalDateTime.now().plusDays(1);
    private final LocalDateTime futureEnd = LocalDateTime.now().plusDays(2);

    @BeforeEach
    void setUp() {
        activityEntity = new ActivityJpaEntity(
                institutionId, "Test Activity", "Description",
                "KDG Campus", ActivityType.EVENT,
                future, futureEnd,
                userId, LocalDateTime.now(), true, ActivityStatus.PENDING
        );
    }

    //  create

    @Test
    void create_asStudent_shouldCreatePendingActivity() {
        activity = mock(Activity.class);

        when(currentUser.getId()).thenReturn(userId);
        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        when(userQueryService.findById(userId))
                .thenReturn(Optional.of(new UserInfo(userId, "test@test.com", "Test",
                        Role.STUDENT, institutionId, UserStatus.APPROVED, null)));
        when(activityMapper.toEntity(any())).thenReturn(activityEntity);
        when(activityJpaRepository.save(any())).thenReturn(activityEntity);
        when(activityMapper.toDomain(activityEntity)).thenReturn(activity);

        Activity result = activityService.create(
                "Test Activity", "Description", "KDG Campus",
                null, null, ActivityType.EVENT, null, future, futureEnd
        );

        assertThat(result).isNotNull();
        verify(activityJpaRepository).save(any());
        verify(eventPublisher).publishEvent(any(ActivityCreatedEvent.class));
    }

    @Test
    void create_asAdmin_shouldCreateApprovedActivity() {
        ActivityJpaEntity approvedEntity = new ActivityJpaEntity(
                institutionId, "Test Activity", "Description",
                "KDG Campus", ActivityType.EVENT,
                future, futureEnd,
                userId, LocalDateTime.now(), true, ActivityStatus.APPROVED
        );
        Activity approvedActivity = mock(Activity.class);
        when(approvedActivity.getStatus()).thenReturn(ActivityStatus.APPROVED);

        when(currentUser.getId()).thenReturn(userId);
        when(currentUser.getRole()).thenReturn(Role.ADMIN);
        when(userQueryService.findById(userId))
                .thenReturn(Optional.of(new UserInfo(userId, "admin@test.com", "Admin",
                        Role.ADMIN, institutionId, UserStatus.APPROVED, null)));
        when(activityMapper.toEntity(any())).thenReturn(approvedEntity);
        when(activityJpaRepository.save(any())).thenReturn(approvedEntity);
        when(activityMapper.toDomain(approvedEntity)).thenReturn(approvedActivity);

        Activity result = activityService.create(
                "Test Activity", "Description", "KDG Campus",
                null, null, ActivityType.EVENT, null, future, futureEnd
        );

        assertThat(result.getStatus()).isEqualTo(ActivityStatus.APPROVED);
    }

    @Test
    void create_withNullUserId_shouldThrowForbidden() {
        when(currentUser.getId()).thenReturn(null);

        assertThatThrownBy(() -> activityService.create(
                "Test", "Desc", "Location",
                null, null, ActivityType.EVENT, null, future, futureEnd
        )).hasMessageContaining("not registered");
    }

    //  update

    @Test
    void update_asOwner_shouldUpdateActivity() {
        activity = mock(Activity.class);
        when(activity.isOwnedBy(userId)).thenReturn(true);
        when(activity.getLocation()).thenReturn("KDG Campus");
        when(activity.getStartDateTime()).thenReturn(future);
        when(activity.getTitle()).thenReturn("New Title");

        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        when(currentUser.getId()).thenReturn(userId);
        when(activityJpaRepository.findById(1)).thenReturn(Optional.of(activityEntity));
        when(activityMapper.toDomain(activityEntity)).thenReturn(activity);

        activityService.update(1, "New Title", "New Desc", "New Location",
                null, null, future, futureEnd);

        verify(activityJpaRepository).save(activityEntity);
        verify(eventPublisher).publishEvent(any(ActivityUpdatedEvent.class));
    }

    @Test
    void update_asStudentNotOwner_shouldThrowForbidden() {
        activity = mock(Activity.class);
        when(activity.isOwnedBy(99)).thenReturn(false);

        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        when(currentUser.getId()).thenReturn(99);
        when(activityJpaRepository.findById(1)).thenReturn(Optional.of(activityEntity));
        when(activityMapper.toDomain(activityEntity)).thenReturn(activity);

        assertThatThrownBy(() -> activityService.update(
                1, "Title", "Desc", "Location",
                null, null, future, futureEnd
        )).hasMessageContaining("own activities");
    }

    @Test
    void update_notFound_shouldThrowNotFound() {
        when(activityJpaRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> activityService.update(
                999, "Title", "Desc", "Location",
                null, null, future, futureEnd
        )).hasMessageContaining("not found");
    }

    //  delete

    @Test
    void delete_asOwner_shouldDeleteActivity() {
        activity = mock(Activity.class);
        when(activity.isOwnedBy(userId)).thenReturn(true);
        when(activity.getTitle()).thenReturn("Test Activity");
        when(activity.getCreatedBy()).thenReturn(userId);

        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        when(currentUser.getId()).thenReturn(userId);
        when(activityJpaRepository.findById(1)).thenReturn(Optional.of(activityEntity));
        when(activityMapper.toDomain(activityEntity)).thenReturn(activity);

        activityService.delete(1);

        verify(activityJpaRepository).delete(activityEntity);
        verify(eventPublisher).publishEvent(any(ActivityDeletedEvent.class));
    }

    @Test
    void delete_asStudentNotOwner_shouldThrowForbidden() {
        activity = mock(Activity.class);
        when(activity.isOwnedBy(99)).thenReturn(false);

        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        when(currentUser.getId()).thenReturn(99);
        when(activityJpaRepository.findById(1)).thenReturn(Optional.of(activityEntity));
        when(activityMapper.toDomain(activityEntity)).thenReturn(activity);

        assertThatThrownBy(() -> activityService.delete(1))
                .hasMessageContaining("own activities");
    }

    @Test
    void delete_notFound_shouldThrowNotFound() {
        when(activityJpaRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> activityService.delete(999))
                .hasMessageContaining("not found");
    }
}