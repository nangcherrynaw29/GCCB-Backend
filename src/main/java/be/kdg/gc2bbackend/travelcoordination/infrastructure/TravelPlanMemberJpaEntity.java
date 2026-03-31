package be.kdg.gc2bbackend.travelcoordination.infrastructure;

import be.kdg.gc2bbackend.travelcoordination.domain.MembershipStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "travel_plan_members")
public class TravelPlanMemberJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "travel_plan_id", nullable = false)
    private TravelPlanJpaEntity travelPlan;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MembershipStatus status;

    protected TravelPlanMemberJpaEntity() {}

    public TravelPlanMemberJpaEntity(TravelPlanJpaEntity travelPlan, Integer userId,
                                     LocalDateTime joinedAt, MembershipStatus status) {
        this.travelPlan = travelPlan;
        this.userId = userId;
        this.joinedAt = joinedAt;
        this.status = status;
    }

    public Integer getId() { return id; }
    public Integer getTravelPlanId() { return travelPlan.getId(); }
    public Integer getUserId() { return userId; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public MembershipStatus getStatus() { return status; }

    public void setStatus(MembershipStatus status) { this.status = status; }
}
