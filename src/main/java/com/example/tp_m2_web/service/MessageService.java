package com.example.tp_m2_web.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Message;
import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.dto.MessageResponseDTO;
import com.example.tp_m2_web.mapper.MessageMapper;
import com.example.tp_m2_web.model.MessageEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.MessageRepository;
import com.example.tp_m2_web.repository.UserRepository;

@Service
public class MessageService {

        private final MessageRepository repository;
        private final MessageMapper mapper;
        private final UserRepository userRepository;

        public MessageService(MessageRepository repository, MessageMapper mapper, UserRepository userRepository) {
                this.repository = repository;
                this.mapper = mapper;
                this.userRepository = userRepository;
        }

        public MessageResponseDTO sendMessage(MessageCreateDTO dto, String username) {
                Assert.notNull(dto, "Message dto cannot be null");

                UserEntity sender = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

                UserEntity receiver = userRepository.findById(dto.receiverId())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Receiver not found"));

                Message message = mapper.toDomain(dto);
                message.setSenderId(sender.getId());
                message.setReceiverId(receiver.getId());
                message.setSentAt(LocalDateTime.now());

                MessageEntity saved = repository.save(toEntity(message));

                return mapper.toDTO(
                                fromEntity(saved),
                                sender.getUsername(),
                                receiver.getUsername());
        }

        public MessageResponseDTO sendNotificationMessage(MessageCreateDTO dto) {
                Assert.notNull(dto, "Message dto cannot be null");

                UserEntity sender = userRepository.findByUsername("System")
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR));

                UserEntity receiver = userRepository.findById(dto.receiverId())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Receiver not found"));

                Message message = mapper.toDomain(dto);
                message.setSenderId(sender.getId());
                message.setReceiverId(receiver.getId());
                message.setSentAt(LocalDateTime.now());

                MessageEntity saved = repository.save(toEntity(message));

                return mapper.toDTO(
                                fromEntity(saved),
                                sender.getUsername(),
                                receiver.getUsername());
        }

        public List<MessageResponseDTO> getConversation(String username, UUID otherUserId) {
                Assert.notNull(otherUserId, "otherUserId cannot be null");

                UserEntity currentUser = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

                UserEntity otherUser = userRepository.findById(otherUserId)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Other user not found"));

                return repository.findConversation(currentUser.getId(), otherUserId)
                                .stream()
                                .map(m -> mapper.toDTO(
                                                fromEntity(m),
                                                m.getSenderId().equals(currentUser.getId()) ? currentUser.getUsername()
                                                                : otherUser.getUsername(),
                                                m.getReceiverId().equals(currentUser.getId())
                                                                ? currentUser.getUsername()
                                                                : otherUser.getUsername()))
                                .collect(Collectors.toList());
        }

        public List<MessageResponseDTO> getInbox(String username) {
                UserEntity user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

                return repository.findByReceiverIdOrderBySentAtDesc(user.getId())
                                .stream()
                                .collect(Collectors.toMap(
                                                MessageEntity::getSenderId,
                                                m -> m,
                                                (existing, replacement) -> existing,
                                                java.util.LinkedHashMap::new))
                                .values()
                                .stream()
                                .map(m -> {
                                        UserEntity sender = userRepository.findById(m.getSenderId())
                                                        .orElseThrow(() -> new ResponseStatusException(
                                                                        HttpStatus.NOT_FOUND, "Sender not found"));

                                        return mapper.toDTO(
                                                        fromEntity(m),
                                                        sender.getUsername(),
                                                        user.getUsername());
                                })
                                .collect(Collectors.toList());
        }

        protected MessageEntity toEntity(Message message) {
                if (message == null)
                        return null;
                MessageEntity entity = new MessageEntity();
                entity.setId(message.getId());
                entity.setSenderId(message.getSenderId());
                entity.setReceiverId(message.getReceiverId());
                entity.setContent(message.getContent());
                entity.setSentAt(message.getSentAt());
                return entity;
        }

        protected Message fromEntity(MessageEntity entity) {
                if (entity == null)
                        return null;
                Message message = new Message(entity.getSenderId(), entity.getReceiverId(), entity.getContent(),
                                entity.getSentAt());
                message.setId(entity.getId());
                return message;
        }
}
