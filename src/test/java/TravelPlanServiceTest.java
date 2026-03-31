import be.kdg.gc2bbackend.shared.application.ActivityQueryService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.travelcoordination.application.TravelPlanService;
import be.kdg.gc2bbackend.travelcoordination.domain.TransportMode;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlan;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanStatus;
import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanJoinedEvent;
import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanLeftEvent;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaEntity;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaRepository;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanMapper;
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
class TravelPlanServiceTest {

    @Mock private TravelPlanJpaRepository travelPlanJpaRepository;
    @Mock private TravelPlanMapper travelPlanMapper;
    @Mock private CurrentUser currentUser;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TravelPlanService travelPlanService;

    private TravelPlanJpaEntity planEntity;
    private TravelPlan plan;
    private final Integer creatorId = 1;
    private final Integer memberId = 2;
    private final Integer activityId = 1;

    @BeforeEach
    void setUp() {
        planEntity = new TravelPlanJpaEntity(
                activityId, creatorId, TransportMode.CAR,
                "KDG Campus", LocalDateTime.now().plusDays(1),
                4, null, TravelPlanStatus.OPEN,
                LocalDateTime.now(), false
        );
    }

    @Test
    void join_asNewMember_shouldSucceed() {
        plan = mock(TravelPlan.class);
        when(plan.isOwnedBy(memberId)).thenReturn(false);
        when(plan.isMember(memberId)).thenReturn(false);

        var newMember = mock(be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanMember.class);
        when(plan.addMember(memberId)).thenReturn(newMember);

        when(currentUser.getId()).thenReturn(memberId);
        when(travelPlanJpaRepository.findById(1)).thenReturn(Optional.of(planEntity));
        when(travelPlanMapper.toDomain(planEntity)).thenReturn(plan);
        when(travelPlanJpaRepository.save(any())).thenReturn(planEntity);

        TravelPlan result = travelPlanService.join(1);

        assertThat(result).isNotNull();
        verify(eventPublisher).publishEvent(any(TravelPlanJoinedEvent.class));
    }

    @Test
    void join_asCreator_shouldThrowConflict() {
        plan = mock(TravelPlan.class);
        when(plan.isOwnedBy(creatorId)).thenReturn(true);

        when(currentUser.getId()).thenReturn(creatorId);
        when(travelPlanJpaRepository.findById(1)).thenReturn(Optional.of(planEntity));
        when(travelPlanMapper.toDomain(planEntity)).thenReturn(plan);

        assertThatThrownBy(() -> travelPlanService.join(1))
                .hasMessageContaining("Creator");
    }

    @Test
    void join_alreadyMember_shouldThrowConflict() {
        plan = mock(TravelPlan.class);
        when(plan.isOwnedBy(memberId)).thenReturn(false);
        when(plan.isMember(memberId)).thenReturn(true);

        when(currentUser.getId()).thenReturn(memberId);
        when(travelPlanJpaRepository.findById(1)).thenReturn(Optional.of(planEntity));
        when(travelPlanMapper.toDomain(planEntity)).thenReturn(plan);

        assertThatThrownBy(() -> travelPlanService.join(1))
                .hasMessageContaining("already a member");
    }

    @Test
    void leave_asMember_shouldSucceed() {
        plan = mock(TravelPlan.class);
        when(plan.isOwnedBy(memberId)).thenReturn(false);

        when(currentUser.getId()).thenReturn(memberId);
        when(travelPlanJpaRepository.findById(1)).thenReturn(Optional.of(planEntity));
        when(travelPlanMapper.toDomain(planEntity)).thenReturn(plan);
        when(travelPlanJpaRepository.save(any())).thenReturn(planEntity);

        travelPlanService.leave(1);

        verify(eventPublisher).publishEvent(any(TravelPlanLeftEvent.class));
    }

    @Test
    void leave_asCreator_shouldThrowConflict() {
        plan = mock(TravelPlan.class);
        when(plan.isOwnedBy(creatorId)).thenReturn(true);

        when(currentUser.getId()).thenReturn(creatorId);
        when(travelPlanJpaRepository.findById(1)).thenReturn(Optional.of(planEntity));
        when(travelPlanMapper.toDomain(planEntity)).thenReturn(plan);

        assertThatThrownBy(() -> travelPlanService.leave(1))
                .hasMessageContaining("Creator cannot leave");
    }}