package be.kdg.gc2bbackend.travelcoordination.api;

import be.kdg.gc2bbackend.travelcoordination.domain.MembershipStatus;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanMember;

import java.time.Instant;
import java.time.ZoneOffset;

public record TravelPlanMemberResponse(
        Integer membershipId,
        Integer userId,
        String userName,
        Instant joinedAt,
        MembershipStatus status,
        String profilePictureUrl
) {
    public static TravelPlanMemberResponse from(TravelPlanMember member, String userName, String profilePictureUrl) {
        return new TravelPlanMemberResponse(
                member.getMembershipId(),
                member.getUserId(),
                userName,
                member.getJoinedAt().toInstant(ZoneOffset.UTC),
                member.getStatus(),
                profilePictureUrl
        );
    }
}
