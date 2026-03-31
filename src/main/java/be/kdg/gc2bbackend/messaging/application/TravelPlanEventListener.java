package be.kdg.gc2bbackend.messaging.application;

import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanCompletedEvent;
import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanCreatedEvent;
import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanDeletedEvent;
import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanJoinedEvent;
import be.kdg.gc2bbackend.travelcoordination.events.TravelPlanLeftEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class TravelPlanEventListener {

    private final ChatService chatService;

    public TravelPlanEventListener(ChatService chatService) {
        this.chatService = chatService;
    }

    @EventListener
    void on(TravelPlanCreatedEvent e) {
        chatService.createForTravelPlan(e.travelPlanId(), e.creatorId());
    }

    @EventListener
    void on(TravelPlanJoinedEvent e) {
        chatService.addMember(e.travelPlanId(), e.userId());
    }

    @EventListener
    void on(TravelPlanLeftEvent e) {
        chatService.removeMember(e.travelPlanId(), e.userId());
    }

    @EventListener
    void on(TravelPlanCompletedEvent e) {
        chatService.archiveByTravelPlan(e.travelPlanId());
    }

    @EventListener
    void on(TravelPlanDeletedEvent e) {
        chatService.deleteByTravelPlan(e.travelPlanId());
    }
}
