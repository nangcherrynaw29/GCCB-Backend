package be.kdg.gc2bbackend.travelcoordination.application;

import be.kdg.gc2bbackend.activitymanagement.events.ActivityCompletedEvent;
import be.kdg.gc2bbackend.activitymanagement.events.ActivityDeletedEvent;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlan;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanStatus;
import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanCompletedEvent;
import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanDeletedEvent;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaEntity;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaRepository;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ActivityEventListener {

    private final TravelPlanJpaRepository travelPlanJpaRepository;
    private final TravelPlanMapper travelPlanMapper;
    private final ApplicationEventPublisher eventPublisher;

    public ActivityEventListener(TravelPlanJpaRepository travelPlanJpaRepository,
                                 TravelPlanMapper travelPlanMapper,
                                 ApplicationEventPublisher eventPublisher) {
        this.travelPlanJpaRepository = travelPlanJpaRepository;
        this.travelPlanMapper = travelPlanMapper;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void on(ActivityCompletedEvent event) {
        List<TravelPlanJpaEntity> entities = travelPlanJpaRepository.findByActivityId(event.activityId());
        for (TravelPlanJpaEntity entity : entities) {
            TravelPlan plan = travelPlanMapper.toDomain(entity);
            if (plan.getStatus() == TravelPlanStatus.OPEN) {
                plan.complete();
                travelPlanMapper.updateEntity(entity, plan);
                travelPlanJpaRepository.save(entity);
                eventPublisher.publishEvent(new TravelPlanCompletedEvent(entity.getId()));
            }
        }
    }

    @EventListener
    public void on(ActivityDeletedEvent event) {
        List<TravelPlanJpaEntity> entities = travelPlanJpaRepository.findByActivityId(event.activityId());
        for (TravelPlanJpaEntity entity : entities) {
            List<Integer> memberIds = entity.getMembers().stream()
                    .filter(m -> !"LEFT".equals(m.getStatus().name()))
                    .map(m -> m.getUserId())
                    .distinct()
                    .toList();
            eventPublisher.publishEvent(new TravelPlanDeletedEvent(
                    entity.getId(), event.title(), memberIds, event.createdBy()));
            travelPlanJpaRepository.delete(entity);
        }
    }
}
