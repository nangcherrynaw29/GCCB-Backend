package be.kdg.gc2bbackend.messaging.domain;

import java.time.LocalDateTime;

public class ChatMessage {

    private Integer id;
    private Integer chatId;
    private Integer senderId;
    private String content;
    private LocalDateTime sentAt;
    private boolean deleted;

    public ChatMessage(Integer chatId, Integer senderId, String content, LocalDateTime sentAt) {
        this.chatId = chatId;
        this.senderId = senderId;
        this.content = content;
        this.sentAt = sentAt;
    }

    public Integer getId() { return id; }
    public Integer getChatId() { return chatId; }
    public Integer getSenderId() { return senderId; }
    public String getContent() { return content; }
    public LocalDateTime getSentAt() { return sentAt; }
    public boolean isDeleted() { return deleted; }

    public void setId(Integer id) { this.id = id; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
}
