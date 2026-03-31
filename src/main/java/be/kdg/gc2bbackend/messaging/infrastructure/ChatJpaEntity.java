package be.kdg.gc2bbackend.messaging.infrastructure;

import be.kdg.gc2bbackend.messaging.domain.ChatStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chats")
public class ChatJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "travel_plan_id", nullable = false)
    private Integer travelPlanId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChatStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "deletion_date")
    private LocalDateTime deletionDate;

    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChatMemberJpaEntity> members = new ArrayList<>();

    protected ChatJpaEntity() {}

    public ChatJpaEntity(Integer travelPlanId, ChatStatus status, LocalDateTime createdAt) {
        this.travelPlanId = travelPlanId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public Integer getTravelPlanId() { return travelPlanId; }
    public ChatStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeletionDate() { return deletionDate; }
    public List<ChatMemberJpaEntity> getMembers() { return members; }

    public void setStatus(ChatStatus status) { this.status = status; }
    public void setDeletionDate(LocalDateTime deletionDate) { this.deletionDate = deletionDate; }
}
