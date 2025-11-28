package com.petadopt.repository;

import com.petadopt.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByApplicationIdOrderByCreatedAtAsc(Long applicationId);

    List<ChatMessage> findBySenderIdAndReceiverIdOrReceiverIdAndSenderIdOrderByCreatedAtDesc(
            Long senderId1, Long receiverId1, Long senderId2, Long receiverId2);

    long countByApplicationIdAndIsReadFalse(Long applicationId);
}
