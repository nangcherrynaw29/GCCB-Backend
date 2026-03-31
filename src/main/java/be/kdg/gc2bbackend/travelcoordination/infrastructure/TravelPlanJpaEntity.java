package be.kdg.gc2bbackend.travelcoordination.infrastructure;

import be.kdg.gc2bbackend.travelcoordination.domain.TransportMode;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "travel_plans")
public class TravelPlanJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "activity_id", nullable = false)
    private Integer activityId;

    @Column(name = "created_by", nullable = false)
    private Integer createdBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "transport_mode", nullable = false)
    private TransportMode transportMode;

    @Column(name = "departure_location", nullable = false)
    private String departureLocation;

    @Column(name = "departure_lat")
    private Double departureLat;

    @Column(name = "departure_lng")
    private Double departureLng;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "max_group_size", nullable = false)
    private int maxGroupSize;

    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TravelPlanStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "travelPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TravelPlanMemberJpaEntity> members = new ArrayList<>();

    @Column(name = "cost_sharing_enabled", nullable = false)
    private boolean costSharingEnabled;

    protected TravelPlanJpaEntity() {}

    public TravelPlanJpaEntity(Integer activityId, Integer createdBy, TransportMode transportMode,
                               String departureLocation, LocalDateTime departureTime,
                               int maxGroupSize, String notes, TravelPlanStatus status,
                               LocalDateTime createdAt, boolean costSharingEnabled) {
        this.activityId = activityId;
        this.createdBy = createdBy;
        this.transportMode = transportMode;
        this.departureLocation = departureLocation;
        this.departureTime = departureTime;
        this.maxGroupSize = maxGroupSize;
        this.notes = notes;
        this.status = status;
        this.createdAt = createdAt;
        this.costSharingEnabled = costSharingEnabled;
    }

    public Integer getId() {return id;}
    public Integer getActivityId() {return activityId;}
    public Integer getCreatedBy() {return createdBy;}
    public TransportMode getTransportMode() {return transportMode;}
    public String getDepartureLocation() {return departureLocation;}
    public Double getDepartureLat() {return departureLat;}
    public Double getDepartureLng() {return departureLng;}
    public LocalDateTime getDepartureTime() {return departureTime;}
    public int getMaxGroupSize() {return maxGroupSize;}
    public String getNotes() {return notes;}
    public TravelPlanStatus getStatus() {return status;}
    public LocalDateTime getCreatedAt() {return createdAt;}
    public List<TravelPlanMemberJpaEntity> getMembers() {return members;}
    public boolean isCostSharingEnabled() {return costSharingEnabled;}

    public void setDepartureLocation(String departureLocation) {this.departureLocation = departureLocation;}
    public void setDepartureLat(Double departureLat) {this.departureLat = departureLat;}
    public void setDepartureLng(Double departureLng) {this.departureLng = departureLng;}
    public void setDepartureTime(LocalDateTime departureTime) {this.departureTime = departureTime;}
    public void setMaxGroupSize(int maxGroupSize) {this.maxGroupSize = maxGroupSize;}
    public void setNotes(String notes) {this.notes = notes;}
    public void setStatus(TravelPlanStatus status) {this.status = status;}
    public void setCostSharingEnabled(boolean costSharingEnabled) {this.costSharingEnabled = costSharingEnabled;}
}
