package be.kdg.gc2bbackend.travelcoordination.infrastructure;

import be.kdg.gc2bbackend.travelcoordination.domain.MembershipStatus;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlan;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanMember;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TravelPlanMapper {

    public TravelPlan toDomain(TravelPlanJpaEntity entity) {
        TravelPlan plan = new TravelPlan(
                entity.getActivityId(),
                entity.getCreatedBy(),
                entity.getTransportMode(),
                entity.getDepartureLocation(),
                entity.getDepartureTime(),
                entity.getMaxGroupSize(),
                entity.getNotes()
        );
        plan.setId(entity.getId());
        plan.setStatus(entity.getStatus());
        plan.setCreatedAt(entity.getCreatedAt());
        plan.setDepartureLat(entity.getDepartureLat());
        plan.setDepartureLng(entity.getDepartureLng());
        plan.setCostSharingEnabled(entity.isCostSharingEnabled());

        List<TravelPlanMember> members = entity.getMembers().stream()
                .map(this::toMemberDomain)
                .toList();
        plan.setMembers(members);

        return plan;
    }

    public TravelPlanJpaEntity toEntity(TravelPlan domain) {
        TravelPlanJpaEntity entity = new TravelPlanJpaEntity(
                domain.getActivityId(),
                domain.getCreatedBy(),
                domain.getTransportMode(),
                domain.getDepartureLocation(),
                domain.getDepartureTime(),
                domain.getMaxGroupSize(),
                domain.getNotes(),
                domain.getStatus(),
                domain.getCreatedAt(),
                domain.isCostSharingEnabled()
        );

        entity.setDepartureLat(domain.getDepartureLat());
        entity.setDepartureLng(domain.getDepartureLng());

        domain.getMembers().stream()
                .map(m -> toMemberEntity(m, entity))
                .forEach(entity.getMembers()::add);

        return entity;
    }

    private TravelPlanMember toMemberDomain(TravelPlanMemberJpaEntity entity) {
        TravelPlanMember member = new TravelPlanMember(entity.getTravelPlanId(), entity.getUserId());
        member.setMembershipId(entity.getId());
        member.setStatus(entity.getStatus());
        member.setJoinedAt(entity.getJoinedAt());
        return member;
    }

    public void updateEntity(TravelPlanJpaEntity entity, TravelPlan domain) {
        entity.setDepartureLocation(domain.getDepartureLocation());
        entity.setDepartureLat(domain.getDepartureLat());
        entity.setDepartureLng(domain.getDepartureLng());
        entity.setDepartureTime(domain.getDepartureTime());
        entity.setMaxGroupSize(domain.getMaxGroupSize());
        entity.setNotes(domain.getNotes());
        entity.setStatus(domain.getStatus());
        entity.setCostSharingEnabled(domain.isCostSharingEnabled());
    }

    public void addMemberToEntity(TravelPlanJpaEntity entity, TravelPlanMember member) {
        entity.getMembers().add(toMemberEntity(member, entity));
    }

    public void syncMemberStatus(TravelPlanJpaEntity entity, Integer userId, MembershipStatus newStatus) {
        entity.getMembers().stream()
                .filter(m -> m.getUserId().equals(userId) && m.getStatus() != MembershipStatus.LEFT)
                .findFirst()
                .ifPresent(m -> m.setStatus(newStatus));
    }

    private TravelPlanMemberJpaEntity toMemberEntity(TravelPlanMember domain, TravelPlanJpaEntity parent) {
        return new TravelPlanMemberJpaEntity(
                parent,
                domain.getUserId(),
                domain.getJoinedAt(),
                domain.getStatus()
        );
    }
}
