package be.kdg.gc2bbackend.travelcoordination.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TravelPlan {

    private Integer id;
    private Integer activityId;
    private Integer createdBy;
    private TransportMode transportMode;
    private String departureLocation;
    private Double departureLat;
    private Double departureLng;
    private LocalDateTime departureTime;
    private int maxGroupSize;
    private String notes;
    private TravelPlanStatus status;
    private LocalDateTime createdAt;
    private List<TravelPlanMember> members;
    private boolean costSharingEnabled;

    public TravelPlan(Integer activityId, Integer createdBy, TransportMode transportMode,
                      String departureLocation, LocalDateTime departureTime,
                      int maxGroupSize, String notes) {

        if (departureLocation == null || departureLocation.isBlank())
            throw new IllegalArgumentException("Departure location cannot be blank");
        if (maxGroupSize != 0 && maxGroupSize < 2)
            throw new IllegalArgumentException("Group size must be 0 (unlimited) or at least 2");
        if (departureTime == null)
            throw new IllegalArgumentException("Departure time is required");

        this.activityId = activityId;
        this.createdBy = createdBy;
        this.transportMode = transportMode;
        this.departureLocation = departureLocation;
        this.departureTime = departureTime;
        this.maxGroupSize = maxGroupSize;
        this.notes = notes;
        this.status = TravelPlanStatus.OPEN;
        this.createdAt = LocalDateTime.now();
        this.members = new ArrayList<>();
        this.costSharingEnabled = false;
    }

    public TravelPlanMember addMember(Integer userId) {
        if (status != TravelPlanStatus.OPEN)
            throw new IllegalStateException("Travel plan is not open for new members");
        if (isFull())
            throw new IllegalStateException("Travel plan is full");
        if (isMember(userId))
            throw new IllegalStateException("User is already a member of this travel plan");
        if (this.createdBy.equals(userId))
            throw new IllegalStateException("Creator is automatically a member");

        TravelPlanMember member = new TravelPlanMember(this.id, userId);
        members.add(member);
        return member;
    }

    public void addCreatorAsMember(Integer userId) {
        TravelPlanMember member = new TravelPlanMember(this.id, userId);
        member.confirm();
        members.add(member);
    }

    public void removeMember(Integer userId) {
        members.stream()
                .filter(m -> m.getUserId().equals(userId) && m.isActive())
                .findFirst()
                .ifPresent(TravelPlanMember::leave);
    }

    public void complete() {
        if (status == TravelPlanStatus.COMPLETED)
            throw new IllegalStateException("Cannot complete an already completed plan");
        this.status = TravelPlanStatus.COMPLETED;
    }

    public void updateDetails(String departureLocation, LocalDateTime departureTime,
                              int maxGroupSize, String notes) {
        if (status != TravelPlanStatus.OPEN)
            throw new IllegalStateException("Only open plans can be updated");
        this.departureLocation = departureLocation;
        this.departureTime = departureTime;
        this.maxGroupSize = maxGroupSize;
        this.notes = notes;
    }

    public boolean isFull() {
        if (maxGroupSize == 0) return false;
        long activeCount = members.stream().filter(TravelPlanMember::isActive).count();
        return activeCount >= maxGroupSize;
    }

    public boolean isMember(Integer userId) {
        return members.stream()
                .anyMatch(m -> m.getUserId().equals(userId) && m.isActive());
    }

    public boolean isOwnedBy(Integer userId) {
        return this.createdBy.equals(userId);
    }

    public int getActiveMemberCount() {
        return (int) members.stream().filter(TravelPlanMember::isActive).count();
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
    public List<TravelPlanMember> getMembers() {return Collections.unmodifiableList(members);}
    public boolean isCostSharingEnabled() {return costSharingEnabled;}

    public void setId(Integer id) {this.id = id;}
    public void setMembers(List<TravelPlanMember> members) {this.members = new ArrayList<>(members);}
    public void setStatus(TravelPlanStatus status) {this.status = status;}
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}
    public void setDepartureLat(Double departureLat) {this.departureLat = departureLat;}
    public void setDepartureLng(Double departureLng) {this.departureLng = departureLng;}
    public void setCostSharingEnabled(boolean costSharingEnabled) {this.costSharingEnabled = costSharingEnabled;}
}
