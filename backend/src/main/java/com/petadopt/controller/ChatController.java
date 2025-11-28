package com.petadopt.controller;

import com.petadopt.dto.ChatMessageDTO;
import com.petadopt.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat", description = "Chat message endpoints")
@Slf4j
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping("/{applicationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get chat history for application")
    public ResponseEntity<List<ChatMessageDTO>> getApplicationMessages(@PathVariable Long applicationId) {
        log.info("Fetching chat messages for application: {}", applicationId);
        List<ChatMessageDTO> messages = chatService.getApplicationMessages(applicationId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/conversation")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get conversation between two users")
    public ResponseEntity<List<ChatMessageDTO>> getConversation(
            @RequestParam Long userId1,
            @RequestParam Long userId2) {
        log.info("Fetching conversation between users: {} and {}", userId1, userId2);
        List<ChatMessageDTO> messages = chatService.getConversation(userId1, userId2);
        return ResponseEntity.ok(messages);
    }

    @PutMapping("/{messageId}/read")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mark message as read")
    public ResponseEntity<?> markAsRead(@PathVariable Long messageId) {
        log.info("Marking message as read: {}", messageId);
        chatService.markAsRead(messageId);
        return ResponseEntity.ok("{\"message\": \"Message marked as read\"}");
    }

    @GetMapping("/{applicationId}/unread-count")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get unread message count")
    public ResponseEntity<?> getUnreadCount(@PathVariable Long applicationId) {
        log.info("Fetching unread count for application: {}", applicationId);
        long unreadCount = chatService.getUnreadCount(applicationId);
        return ResponseEntity.ok("{\"unreadCount\": " + unreadCount + "}");
    }
}
