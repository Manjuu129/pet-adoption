package com.petadopt.websocket;

import com.petadopt.dto.ChatMessageDTO;
import com.petadopt.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@Slf4j
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat/send")
    public void sendMessage(@Payload ChatMessageDTO message) {
        log.info("Received chat message from {} to {}", message.getSenderId(), message.getReceiverId());

        // Save message to database
        ChatMessageDTO savedMessage = chatService.saveMessage(
                message.getSenderId(),
                message.getReceiverId(),
                message.getApplicationId(),
                message.getMessage()
        );

        // Send to application topic for real-time updates
        messagingTemplate.convertAndSend(
                "/topic/chat/" + message.getApplicationId(),
                savedMessage
        );

        // Send to receiver's personal queue
        messagingTemplate.convertAndSendToUser(
                message.getReceiverId().toString(),
                "/queue/messages",
                savedMessage
        );
    }

    @MessageMapping("/chat/typing/{applicationId}")
    public void typingIndicator(@DestinationVariable Long applicationId, @Payload String userId) {
        messagingTemplate.convertAndSend(
                "/topic/chat/" + applicationId,
                "{\"type\":\"typing\",\"userId\":" + userId + "}"
        );
    }

    @MessageMapping("/chat/read/{applicationId}/{userId}")
    public void markAsRead(@DestinationVariable Long applicationId, @DestinationVariable Long userId) {
        chatService.markAllAsRead(applicationId, userId);
        messagingTemplate.convertAndSend(
                "/topic/chat/" + applicationId,
                "{\"type\":\"read\",\"userId\":" + userId + "}"
        );
    }
}
