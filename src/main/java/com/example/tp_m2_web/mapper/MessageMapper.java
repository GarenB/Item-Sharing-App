package com.example.tp_m2_web.mapper;

import org.springframework.stereotype.Component;

import com.example.tp_m2_web.domain.Message;
import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.dto.MessageResponseDTO;

@Component
public class MessageMapper {

    public Message updateFromDto(MessageCreateDTO dto, Message existing) {
        if ( dto == null ) {
            return existing;
        }

        existing.setReceiverId( dto.receiverId() );
        existing.setContent( dto.content() );

        return existing;
    }

    public MessageResponseDTO toDTO(Message message, String senderUsername, String receiverUsername) {
        return new MessageResponseDTO(
                message.getId(),
                message.getSenderId(),
                message.getReceiverId(),
                senderUsername,
                receiverUsername,
                message.getContent(),
                message.getSentAt());
    }

    public Message toDomain(MessageCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Message message = new Message();

        message.setReceiverId( dto.receiverId() );
        message.setContent( dto.content() );

        return message;
    }
}
