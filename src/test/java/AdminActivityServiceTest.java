
import be.kdg.gc2bbackend.activitymanagement.application.AdminActivityService;
import be.kdg.gc2bbackend.activitymanagement.domain.Activity;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityType;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityApprovedEvent;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityRejectedEvent;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaEntity;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaRepository;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityMapper;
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
class AdminActivityServiceTest {

    @Mock private ActivityJpaRepository activityJpaRepository;
    @Mock private ActivityMapper activityMapper;
    @Mock private CurrentUser currentUser;
    @Mock private UserQueryService userQueryService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private AdminActivityService adminActivityService;

    private ActivityJpaEntity pendingEntity;
    private Activity pendingActivity;
    private final Integer adminId = 1;
    private final Integer institutionId = 1;

    @BeforeEach
    void setUp() {
        pendingEntity = new ActivityJpaEntity(
                institutionId, "Pending Activity", "Description",
                "KDG Campus", ActivityType.EVENT,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                2, LocalDateTime.now(), true, ActivityStatus.PENDING
        );

        when(currentUser.getId()).thenReturn(adminId);
        when(userQueryService.findById(adminId))
                .thenReturn(Optional.of(new UserInfo(adminId, "admin@test.com", "Admin",
                        Role.ADMIN, institutionId, UserStatus.APPROVED, null)));
    }

    @Test
    void approveActivity_shouldSetStatusApproved() {
        pendingActivity = mock(Activity.class);
        when(pendingActivity.getStatus()).thenReturn(ActivityStatus.PENDING);

        when(activityJpaRepository.findById(1)).thenReturn(Optional.of(pendingEntity));
        when(activityMapper.toDomain(pendingEntity)).thenReturn(pendingActivity);

        adminActivityService.approveActivity(1);

        verify(activityJpaRepository).save(pendingEntity);
        verify(eventPublisher).publishEvent(any(ActivityApprovedEvent.class));
    }

    @Test
    void approveActivity_alreadyApproved_shouldThrowConflict() {
        ActivityJpaEntity approvedEntity = new ActivityJpaEntity(
                institutionId, "Activity", "Desc", "Location",
                ActivityType.EVENT,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                2, LocalDateTime.now(), true, ActivityStatus.APPROVED
        );
        Activity approvedActivity = mock(Activity.class);
        when(approvedActivity.getStatus()).thenReturn(ActivityStatus.APPROVED);

        when(activityJpaRepository.findById(1)).thenReturn(Optional.of(approvedEntity));
        when(activityMapper.toDomain(approvedEntity)).thenReturn(approvedActivity);

        assertThatThrownBy(() -> adminActivityService.approveActivity(1))
                .hasMessageContaining("pending");
    }

    @Test
    void rejectActivity_shouldSetStatusRejected() {
        pendingActivity = mock(Activity.class);
        when(pendingActivity.getStatus()).thenReturn(ActivityStatus.PENDING);

        when(activityJpaRepository.findById(1)).thenReturn(Optional.of(pendingEntity));
        when(activityMapper.toDomain(pendingEntity)).thenReturn(pendingActivity);

        adminActivityService.rejectEvent(1, "Inappropriate content");

        verify(activityJpaRepository).save(pendingEntity);
        verify(eventPublisher).publishEvent(any(ActivityRejectedEvent.class));
    }

    @Test
    void approveActivity_fromDifferentInstitution_shouldThrowForbidden() {
        ActivityJpaEntity otherInstitutionEntity = new ActivityJpaEntity(
                99, "Activity", "Desc", "Location",
                ActivityType.EVENT,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                2, LocalDateTime.now(), true, ActivityStatus.PENDING
        );

        when(activityJpaRepository.findById(1)).thenReturn(Optional.of(otherInstitutionEntity));

        assertThatThrownBy(() -> adminActivityService.approveActivity(1))
                .hasMessageContaining("institution");
    }
}
