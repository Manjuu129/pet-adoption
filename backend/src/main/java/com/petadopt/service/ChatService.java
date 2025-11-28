package com.petadopt.service;

import com.petadopt.dto.ChatMessageDTO;
import com.petadopt.model.Application;
import com.petadopt.model.ChatMessage;
import com.petadopt.model.User;
import com.petadopt.repository.ApplicationRepository;
import com.petadopt.repository.ChatMessageRepository;
import com.petadopt.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    public ChatMessageDTO saveMessage(Long senderId, Long receiverId, Long applicationId, String message) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        ChatMessage chatMessage = ChatMessage.builder()
                .sender(sender)
                .receiver(receiver)
                .application(application)
                .message(message)
                .isRead(false)
                .build();

        chatMessage = chatMessageRepository.save(chatMessage);
        log.info("Chat message saved: from {} to {}", senderId, receiverId);
        return convertToDTO(chatMessage);
    }

    public List<ChatMessageDTO> getApplicationMessages(Long applicationId) {
        return chatMessageRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ChatMessageDTO> getConversation(Long userId1, Long userId2) {
        return chatMessageRepository.findBySenderIdAndReceiverIdOrReceiverIdAndSenderIdOrderByCreatedAtDesc(
                userId1, userId2, userId1, userId2
        )
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAsRead(Long messageId) {
        chatMessageRepository.findById(messageId).ifPresent(message -> {
            message.setIsRead(true);
            chatMessageRepository.save(message);
        });
    }

    @Transactional
    public void markAllAsRead(Long applicationId, Long userId) {
        chatMessageRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId)
                .stream()
                .filter(m -> m.getReceiver().getId().equals(userId))
                .forEach(m -> {
                    m.setIsRead(true);
                    chatMessageRepository.save(m);
                });
    }

    public long getUnreadCount(Long applicationId) {
        return chatMessageRepository.countByApplicationIdAndIsReadFalse(applicationId);
    }

    private ChatMessageDTO convertToDTO(ChatMessage message) {
        return ChatMessageDTO.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .receiverId(message.getReceiver().getId())
                .applicationId(message.getApplication().getId())
                .message(message.getMessage())
                .isRead(message.getIsRead())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
