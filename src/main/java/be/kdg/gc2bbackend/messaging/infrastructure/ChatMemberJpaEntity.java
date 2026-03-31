package be.kdg.gc2bbackend.messaging.infrastructure;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_members", uniqueConstraints = @UniqueConstraint(columnNames = {"chat_id", "user_id"}))
public class ChatMemberJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)
    private ChatJpaEntity chat;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    protected ChatMemberJpaEntity() {}

    public ChatMemberJpaEntity(ChatJpaEntity chat, Integer userId, LocalDateTime joinedAt) {
        this.chat = chat;
        this.userId = userId;
        this.joinedAt = joinedAt;
    }

    public Integer getId() { return id; }
    public Integer getUserId() { return userId; }
}
