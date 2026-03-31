package be.kdg.gc2bbackend.messaging.infrastructure;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
public class ChatMessageJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "chat_id", nullable = false)
    private Integer chatId;

    @Column(name = "sender_id", nullable = false)
    private Integer senderId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    protected ChatMessageJpaEntity() {}

    public ChatMessageJpaEntity(Integer chatId, Integer senderId, String content, LocalDateTime sentAt) {
        this.chatId = chatId;
        this.senderId = senderId;
        this.content = content;
        this.sentAt = sentAt;
        this.deleted = false;
    }

    public Integer getId() { return id; }
    public Integer getChatId() { return chatId; }
    public Integer getSenderId() { return senderId; }
    public String getContent() { return content; }
    public LocalDateTime getSentAt() { return sentAt; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
}
