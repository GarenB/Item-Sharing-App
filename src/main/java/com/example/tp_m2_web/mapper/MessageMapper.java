package com.example.tp_m2_web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.example.tp_m2_web.domain.Message;
import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.dto.MessageResponseDTO;

@Mapper(componentModel = "spring")
public interface MessageMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "senderId", ignore = true)
    @Mapping(target = "sentAt", ignore = true)
    Message updateFromDto(MessageCreateDTO dto, @MappingTarget Message existing);

    default MessageResponseDTO toDTO(Message message, String senderUsername, String receiverUsername) {
        return new MessageResponseDTO(
                message.getId(),
                message.getSenderId(),
                message.getReceiverId(),
                senderUsername,
                receiverUsername,
                message.getContent(),
                message.getSentAt());
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "senderId", ignore = true)
    @Mapping(target = "sentAt", ignore = true)
    Message toDomain(MessageCreateDTO dto);
}
