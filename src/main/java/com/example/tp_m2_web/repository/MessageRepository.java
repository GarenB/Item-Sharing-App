package com.example.tp_m2_web.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.tp_m2_web.model.MessageEntity;

public interface MessageRepository extends JpaRepository<MessageEntity, UUID> {

    @Query("""
                SELECT m FROM MessageEntity m
                WHERE (m.senderId = :user1 AND m.receiverId = :user2)
                   OR (m.senderId = :user2 AND m.receiverId = :user1)
                ORDER BY m.sentAt ASC
            """)
    List<MessageEntity> findConversation(UUID user1, UUID user2);

    List<MessageEntity> findByReceiverIdOrderBySentAtDesc(UUID receiverId);
}
