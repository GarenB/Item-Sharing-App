package com.example.tp_m2_web.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Message;
import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.dto.MessageResponseDTO;
import com.example.tp_m2_web.mapper.MessageMapper;
import com.example.tp_m2_web.model.MessageEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.MessageRepository;
import com.example.tp_m2_web.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository repository;
    @Mock
    private MessageMapper mapper;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MessageService messageService;

    private UserEntity sender;
    private UserEntity receiver;
    private MessageCreateDTO createDTO;

    @BeforeEach
    void setUp() {
        sender = new UserEntity();
        sender.setId(UUID.randomUUID());
        sender.setUsername("senderUser");

        receiver = new UserEntity();
        receiver.setId(UUID.randomUUID());
        receiver.setUsername("receiverUser");

        createDTO = new MessageCreateDTO(receiver.getId(), "Hello world!");
    }

    @Test
    void sendMessage_ShouldSucceed_WhenUsersExist() {
        Message domainMessage = new Message(sender.getId(), receiver.getId(), "Hello world!", LocalDateTime.now());

        MessageResponseDTO expectedDTO = new MessageResponseDTO(
                UUID.randomUUID(),
                sender.getId(),
                receiver.getId(),
                "senderUser",
                "receiverUser",
                "Hello world!",
                LocalDateTime.now());

        when(userRepository.findByUsername("senderUser")).thenReturn(Optional.of(sender));
        when(userRepository.findById(receiver.getId())).thenReturn(Optional.of(receiver));
        when(mapper.toDomain(any(MessageCreateDTO.class))).thenReturn(domainMessage);
        when(repository.save(any(MessageEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toDTO(any(), anyString(), anyString())).thenReturn(expectedDTO);

        MessageResponseDTO result = messageService.sendMessage(createDTO, "senderUser");

        assertNotNull(result);
        assertEquals("Hello world!", result.content());
        verify(repository, times(1)).save(any());
    }

    @Test
    void sendMessage_ShouldThrowException_WhenSenderNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            messageService.sendMessage(createDTO, "unknown");
        });
    }

    @Test
    void sendMessage_ShouldThrowException_WhenReceiverNotFound() {
        when(userRepository.findByUsername("senderUser")).thenReturn(Optional.of(sender));
        when(userRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            messageService.sendMessage(createDTO, "senderUser");
        });
    }
}