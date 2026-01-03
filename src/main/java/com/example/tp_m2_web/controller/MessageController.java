package com.example.tp_m2_web.controller;

import java.util.UUID;
import java.util.stream.StreamSupport;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.example.tp_m2_web.domain.Message;
import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.dto.MessageResponseDTO;
import com.example.tp_m2_web.mapper.MessageMapper;
import com.example.tp_m2_web.service.MessageService;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;
    private final MessageMapper messageMapper;

    public MessageController(MessageService messageService,
            MessageMapper messageMapper) {
        this.messageService = messageService;
        this.messageMapper = messageMapper;
    }

    @PostMapping
    public ResponseEntity<MessageResponseDTO> sendMessage(
            @Valid @RequestBody MessageCreateDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        Message message = messageService.sendMessage(
                dto,
                userDetails.getUsername());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(messageMapper.toDTO(message));
    }

    @GetMapping("/conversation/{otherUserId}")
    public Iterable<MessageResponseDTO> getConversation(
            @PathVariable UUID otherUserId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return StreamSupport
                .stream(
                        messageService
                                .getConversation(userDetails.getUsername(), otherUserId)
                                .spliterator(),
                        false)
                .map(messageMapper::toDTO)
                .toList();
    }

    @GetMapping("/inbox")
    public Iterable<MessageResponseDTO> inbox(
            @AuthenticationPrincipal UserDetails userDetails) {

        return StreamSupport
                .stream(
                        messageService
                                .getInbox(userDetails.getUsername())
                                .spliterator(),
                        false)
                .map(messageMapper::toDTO)
                .toList();
    }
}
