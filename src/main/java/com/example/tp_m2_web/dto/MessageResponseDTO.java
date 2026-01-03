package com.example.tp_m2_web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageResponseDTO(
                UUID id,
                UUID senderId,
                UUID receiverId,
                String senderUsername,
                String receiverUsername,
                String content,
                LocalDateTime sentAt) {
}
