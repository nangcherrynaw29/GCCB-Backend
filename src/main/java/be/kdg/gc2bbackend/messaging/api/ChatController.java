package be.kdg.gc2bbackend.messaging.api;

import be.kdg.gc2bbackend.messaging.application.ChatService;
import be.kdg.gc2bbackend.shared.application.UserQueryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatService chatService;
    private final UserQueryService userQueryService;

    public ChatController(ChatService chatService, UserQueryService userQueryService) {
        this.chatService = chatService;
        this.userQueryService = userQueryService;
    }

    @GetMapping
    public List<ChatResponse> getMyChats() {
        return chatService.getMyChats();
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
    public List<ChatResponse> getAllChats() {
        return chatService.getAllChats();
    }

    @GetMapping("/{chatId}")
    public ChatResponse getChatById(@PathVariable Integer chatId) {
        return chatService.getChatById(chatId);
    }

    @GetMapping("/by-travel-plan/{travelPlanId}")
    public ChatResponse getChatByTravelPlan(@PathVariable Integer travelPlanId) {
        return chatService.getChatByTravelPlan(travelPlanId);
    }

    @GetMapping("/{chatId}/messages")
    public List<ChatMessageResponse> getMessages(@PathVariable Integer chatId) {
        return chatService.getMessages(chatId);
    }

    @PostMapping("/{chatId}/leave")
    public ResponseEntity<Void> leaveChat(@PathVariable Integer chatId) {
        chatService.leaveChat(chatId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{chatId}/extend")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
    public ChatResponse extendChat(@PathVariable Integer chatId) {
        return chatService.extendChat(chatId);
    }

    @DeleteMapping("/{chatId}/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Integer chatId,
                                              @PathVariable Integer messageId) {
        chatService.deleteMessage(chatId, messageId);
        return ResponseEntity.noContent().build();
    }

    @MessageMapping("/chat/{chatId}/send")
    public void sendMessage(@DestinationVariable Integer chatId,
                            @Payload String content,
                            Principal principal) {
        if (!(principal instanceof Authentication auth)) return;
        if (!(auth.getPrincipal() instanceof OAuth2User oauth2User)) return;
        String email = oauth2User.getAttribute("preferred_username");
        if (email == null) email = oauth2User.getAttribute("email");
        if (email == null) return;
        final String resolvedEmail = email;
        userQueryService.findByEmail(resolvedEmail)
                .ifPresent(userInfo -> chatService.sendMessage(chatId, content, userInfo.id()));
    }

    @MessageExceptionHandler(ResponseStatusException.class)
    @SendToUser("/queue/errors")
    public String handleMessageException(ResponseStatusException e) {
        return e.getReason();
    }
}
