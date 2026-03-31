package be.kdg.gc2bbackend.travelcoordination.domain;

import java.time.LocalDateTime;

public class TravelPlanMember {

    private Integer membershipId;
    private Integer travelPlanId;
    private Integer userId;
    private LocalDateTime joinedAt;
    private MembershipStatus status;

    public TravelPlanMember(Integer travelPlanId, Integer userId) {
        this.travelPlanId = travelPlanId;
        this.userId = userId;
        this.joinedAt = LocalDateTime.now();
        this.status = MembershipStatus.PENDING;
    }

    public void confirm() {
        if (this.status != MembershipStatus.PENDING)
            throw new IllegalStateException("Only pending memberships can be confirmed");
        this.status = MembershipStatus.CONFIRMED;
    }

    public void leave() {
        if (this.status == MembershipStatus.LEFT)
            throw new IllegalStateException("Already left this travel plan");
        this.status = MembershipStatus.LEFT;
    }

    public boolean isActive() {
        return status == MembershipStatus.CONFIRMED || status == MembershipStatus.PENDING;
    }

    public Integer getMembershipId() {return membershipId;}
    public Integer getTravelPlanId() {return travelPlanId;}
    public Integer getUserId() {return userId;}
    public LocalDateTime getJoinedAt() {return joinedAt;}
    public MembershipStatus getStatus() {return status;}

    public void setMembershipId(Integer membershipId) {this.membershipId = membershipId;}
    public void setStatus(MembershipStatus status) {this.status = status;}
    public void setJoinedAt(LocalDateTime joinedAt) {this.joinedAt = joinedAt;}
}
