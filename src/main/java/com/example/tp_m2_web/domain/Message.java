package com.example.tp_m2_web.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Message {

    private UUID id;
    private UUID senderId;
    private UUID receiverId;
    private String content;
    private LocalDateTime sentAt;

    public Message() {
    }

    public Message(UUID senderId, UUID receiverId, String content, LocalDateTime sentAt) {
        if (senderId == null)
            throw new IllegalArgumentException("senderId cannot be null");
        if (receiverId == null)
            throw new IllegalArgumentException("receiverId cannot be null");
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("content cannot be null or blank");

        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.sentAt = sentAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSenderId() {
        return senderId;
    }

    public void setSenderId(UUID senderId) {
        this.senderId = senderId;
    }

    public UUID getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(UUID receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}
