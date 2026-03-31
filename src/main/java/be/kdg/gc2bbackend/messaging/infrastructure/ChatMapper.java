package be.kdg.gc2bbackend.messaging.infrastructure;

import be.kdg.gc2bbackend.messaging.domain.Chat;
import be.kdg.gc2bbackend.messaging.domain.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ChatMapper {

    public Chat toDomain(ChatJpaEntity entity) {
        Chat chat = new Chat(entity.getTravelPlanId(), entity.getCreatedAt());
        chat.setId(entity.getId());
        chat.setStatus(entity.getStatus());
        chat.setDeletionDate(entity.getDeletionDate());
        List<Integer> memberIds = entity.getMembers().stream()
                .map(ChatMemberJpaEntity::getUserId)
                .toList();
        chat.setMemberIds(memberIds);
        return chat;
    }

    public ChatMessage toDomain(ChatMessageJpaEntity entity) {
        ChatMessage msg = new ChatMessage(entity.getChatId(), entity.getSenderId(),
                entity.getContent(), entity.getSentAt());
        msg.setId(entity.getId());
        msg.setDeleted(entity.isDeleted());
        return msg;
    }

    public ChatJpaEntity toEntity(Chat chat) {
        return new ChatJpaEntity(chat.getTravelPlanId(), chat.getStatus(), chat.getCreatedAt());
    }

    public ChatMessageJpaEntity toEntity(ChatMessage msg) {
        return new ChatMessageJpaEntity(msg.getChatId(), msg.getSenderId(), msg.getContent(), msg.getSentAt());
    }
}
