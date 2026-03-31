package be.kdg.gc2bbackend.messaging.application;

import be.kdg.gc2bbackend.messaging.api.ChatMessageResponse;
import be.kdg.gc2bbackend.messaging.api.ChatResponse;
import be.kdg.gc2bbackend.messaging.domain.Chat;
import be.kdg.gc2bbackend.messaging.domain.ChatMessage;
import be.kdg.gc2bbackend.messaging.domain.ChatStatus;
import be.kdg.gc2bbackend.messaging.infrastructure.*;
import be.kdg.gc2bbackend.shared.application.TravelPlanQueryService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.TravelPlanInfo;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatService {

    private static final int CHAT_RETENTION_DAYS = 90;
    private static final int CHAT_EXTENSION_DAYS = 30;

    private final ChatJpaRepository chatRepository;
    private final ChatMemberJpaRepository memberRepository;
    private final ChatMessageJpaRepository messageRepository;
    private final ChatMapper chatMapper;
    private final CurrentUser currentUser;
    private final UserQueryService userQueryService;
    private final TravelPlanQueryService travelPlanQueryService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatService(ChatJpaRepository chatRepository,
                       ChatMemberJpaRepository memberRepository,
                       ChatMessageJpaRepository messageRepository,
                       ChatMapper chatMapper,
                       CurrentUser currentUser,
                       UserQueryService userQueryService,
                       TravelPlanQueryService travelPlanQueryService,
                       SimpMessagingTemplate messagingTemplate) {
        this.chatRepository = chatRepository;
        this.memberRepository = memberRepository;
        this.messageRepository = messageRepository;
        this.chatMapper = chatMapper;
        this.currentUser = currentUser;
        this.userQueryService = userQueryService;
        this.travelPlanQueryService = travelPlanQueryService;
        this.messagingTemplate = messagingTemplate;
    }

    public void createForTravelPlan(Integer travelPlanId, Integer creatorId) {
        Chat chat = new Chat(travelPlanId, LocalDateTime.now());
        ChatJpaEntity entity = chatMapper.toEntity(chat);
        entity = chatRepository.save(entity);
        entity.getMembers().add(new ChatMemberJpaEntity(entity, creatorId, LocalDateTime.now()));
    }

    public void addMember(Integer travelPlanId, Integer userId) {
        ChatJpaEntity chat = findChatByTravelPlanId(travelPlanId);
        if (memberRepository.isNotMember(chat.getId(), userId)) {
            chat.getMembers().add(new ChatMemberJpaEntity(chat, userId, LocalDateTime.now()));
        }
    }

    public void removeMember(Integer travelPlanId, Integer userId) {
        ChatJpaEntity chat = findChatByTravelPlanId(travelPlanId);
        memberRepository.deleteByChat_IdAndUserId(chat.getId(), userId);
    }

    public ChatResponse getChatById(Integer chatId) {
        ChatJpaEntity chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found"));
        requireMembership(chatId);
        TravelPlanInfo planInfo = travelPlanQueryService.findById(chat.getTravelPlanId()).orElse(null);
        return toResponse(chatMapper.toDomain(chat), planInfo);
    }

    public ChatResponse getChatByTravelPlan(Integer travelPlanId) {
        ChatJpaEntity chat = chatRepository.findByTravelPlanId(travelPlanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No chat for this travel plan"));
        requireMembership(chat.getId());
        TravelPlanInfo planInfo = travelPlanQueryService.findById(travelPlanId).orElse(null);
        return toResponse(chatMapper.toDomain(chat), planInfo);
    }

    public List<ChatResponse> getMyChats() {
        List<ChatJpaEntity> chats = chatRepository.findByMemberUserId(currentUser.getId());
        if (chats.isEmpty()) return List.of();
        Set<Integer> travelPlanIds = chats.stream()
                .map(ChatJpaEntity::getTravelPlanId)
                .collect(Collectors.toSet());
        Map<Integer, TravelPlanInfo> planInfoMap = travelPlanQueryService.findAllByIds(travelPlanIds);
        Set<Integer> chatIds = chats.stream().map(ChatJpaEntity::getId).collect(Collectors.toSet());
        List<ChatMessageJpaEntity> recentMsgs =
                messageRepository.findByChatIdInAndDeletedFalseOrderBySentAtDesc(chatIds);
        Map<Integer, ChatMessageJpaEntity> lastMsgMap = new HashMap<>();
        for (ChatMessageJpaEntity msg : recentMsgs) {
            lastMsgMap.putIfAbsent(msg.getChatId(), msg);
        }
        return chats.stream()
                .map(chatMapper::toDomain)
                .map(c -> toResponse(c, planInfoMap.get(c.getTravelPlanId()), lastMsgMap.get(c.getId())))
                .toList();
    }

    public List<ChatMessageResponse> getMessages(Integer chatId) {
        requireMembership(chatId);
        List<ChatMessageJpaEntity> entities =
                messageRepository.findByChatIdOrderBySentAtAsc(chatId);
        Set<Integer> senderIds = entities.stream()
                .map(ChatMessageJpaEntity::getSenderId)
                .collect(Collectors.toSet());
        Map<Integer, UserInfo> users = userQueryService.findAllByIds(senderIds);
        return entities.stream().map(e -> {
            ChatMessage msg = chatMapper.toDomain(e);
            String name = users.containsKey(msg.getSenderId())
                    ? users.get(msg.getSenderId()).name()
                    : "Unknown";
            return toMessageResponse(msg, name);
        }).toList();
    }

    public void sendMessage(Integer chatId, String content, Integer senderId) {
        if (memberRepository.isNotMember(chatId, senderId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a member of this chat");
        }
        ChatJpaEntity chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found"));
        if (chat.getStatus() == ChatStatus.ARCHIVED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chat is archived — no new messages");
        }
        ChatMessage msg = new ChatMessage(chatId, senderId, content, LocalDateTime.now());
        ChatMessageJpaEntity entity = chatMapper.toEntity(msg);
        entity = messageRepository.save(entity);
        msg = chatMapper.toDomain(entity);
        String senderName = userQueryService.findById(senderId)
                .map(UserInfo::name).orElse("Unknown");
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, toMessageResponse(msg, senderName));
    }

    public void deleteMessage(Integer chatId, Integer messageId) {
        requireMembership(chatId);
        ChatMessageJpaEntity msg = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found"));
        if (!msg.getChatId().equals(chatId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message does not belong to this chat");
        }
        if (!msg.getSenderId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own messages");
        }
        msg.setDeleted(true);
        messageRepository.save(msg);
        String senderName = userQueryService.findById(msg.getSenderId())
                .map(UserInfo::name).orElse("Unknown");
        ChatMessage domainMsg = chatMapper.toDomain(msg);
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, toMessageResponse(domainMsg, senderName));
    }

    public void leaveChat(Integer chatId) {
        requireMembership(chatId);
        memberRepository.deleteByChat_IdAndUserId(chatId, currentUser.getId());
    }

    public void archiveByTravelPlan(Integer travelPlanId) {
        chatRepository.findByTravelPlanId(travelPlanId).ifPresent(chat -> {
            chat.setStatus(ChatStatus.ARCHIVED);
            chat.setDeletionDate(LocalDateTime.now().plusDays(CHAT_RETENTION_DAYS));
            chatRepository.save(chat);
        });
    }

    public ChatResponse extendChat(Integer chatId) {
        ChatJpaEntity chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found"));
        if (chat.getStatus() != ChatStatus.ARCHIVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only archived chats can be extended");
        }
        LocalDateTime base = chat.getDeletionDate() != null ? chat.getDeletionDate() : LocalDateTime.now();
        chat.setDeletionDate(base.plusDays(CHAT_EXTENSION_DAYS));
        chatRepository.save(chat);
        TravelPlanInfo planInfo = travelPlanQueryService.findById(chat.getTravelPlanId()).orElse(null);
        return toResponse(chatMapper.toDomain(chat), planInfo);
    }

    public void deleteByTravelPlan(Integer travelPlanId) {
        chatRepository.findByTravelPlanId(travelPlanId).ifPresent(chat -> {
            messageRepository.deleteAllByChatId(chat.getId());
            chatRepository.delete(chat);
        });
    }

    public List<ChatResponse> getAllChats() {
        List<ChatJpaEntity> chats = chatRepository.findAll();
        Set<Integer> travelPlanIds = chats.stream()
                .map(ChatJpaEntity::getTravelPlanId)
                .collect(Collectors.toSet());
        Map<Integer, TravelPlanInfo> planInfoMap = travelPlanQueryService.findAllByIds(travelPlanIds);
        return chats.stream()
                .map(chatMapper::toDomain)
                .map(c -> toResponse(c, planInfoMap.get(c.getTravelPlanId())))
                .toList();
    }

    @Scheduled(cron = "0 0 * * * *")
    public void deleteExpiredChats() {
        List<ChatJpaEntity> expired = chatRepository.findExpiredArchivedChats(LocalDateTime.now());
        for (ChatJpaEntity chat : expired) {
            messageRepository.deleteAllByChatId(chat.getId());
            chatRepository.delete(chat);
        }
    }

    private ChatJpaEntity findChatByTravelPlanId(Integer travelPlanId) {
        return chatRepository.findByTravelPlanId(travelPlanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No chat for travel plan " + travelPlanId));
    }

    private void requireMembership(Integer chatId) {
        if (memberRepository.isNotMember(chatId, currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a member of this chat");
        }
    }

    private ChatResponse toResponse(Chat chat, TravelPlanInfo planInfo) {
        return toResponse(chat, planInfo, null);
    }

    private ChatResponse toResponse(Chat chat, TravelPlanInfo planInfo, ChatMessageJpaEntity lastMsg) {
        return new ChatResponse(
                chat.getId(),
                chat.getTravelPlanId(),
                planInfo != null ? planInfo.activityTitle() : null,
                planInfo != null ? planInfo.transportMode() : null,
                chat.getStatus(),
                chat.getCreatedAt().toInstant(ZoneOffset.UTC),
                chat.getMemberIds(),
                lastMsg != null ? lastMsg.getContent() : null,
                lastMsg != null ? lastMsg.getSentAt().toInstant(ZoneOffset.UTC) : null,
                chat.getDeletionDate() != null ? chat.getDeletionDate().toInstant(ZoneOffset.UTC) : null
        );
    }

    private ChatMessageResponse toMessageResponse(ChatMessage msg, String senderName) {
        return new ChatMessageResponse(
                msg.getId(),
                msg.getChatId(),
                msg.getSenderId(),
                senderName,
                msg.getContent(),
                msg.getSentAt().toInstant(ZoneOffset.UTC),
                msg.isDeleted()
        );
    }
}
