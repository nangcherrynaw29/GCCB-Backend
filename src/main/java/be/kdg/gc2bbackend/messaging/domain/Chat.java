package be.kdg.gc2bbackend.messaging.domain;

import java.time.LocalDateTime;
import java.util.List;

public class Chat {

    private Integer id;
    private Integer travelPlanId;
    private ChatStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime deletionDate;
    private List<Integer> memberIds;

    public Chat(Integer travelPlanId, LocalDateTime createdAt) {
        this.travelPlanId = travelPlanId;
        this.status = ChatStatus.ACTIVE;
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public Integer getTravelPlanId() { return travelPlanId; }
    public ChatStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeletionDate() { return deletionDate; }
    public List<Integer> getMemberIds() { return memberIds; }

    public void setId(Integer id) { this.id = id; }
    public void setStatus(ChatStatus status) { this.status = status; }
    public void setDeletionDate(LocalDateTime deletionDate) { this.deletionDate = deletionDate; }
    public void setMemberIds(List<Integer> memberIds) { this.memberIds = memberIds; }
}
