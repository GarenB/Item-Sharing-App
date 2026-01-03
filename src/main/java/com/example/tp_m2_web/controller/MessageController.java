package com.example.tp_m2_web.controller;

import java.util.UUID;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.dto.MessageResponseDTO;
import com.example.tp_m2_web.service.MessageService;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<MessageResponseDTO> sendMessage(
            @Valid @RequestBody MessageCreateDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        MessageResponseDTO response = messageService.sendMessage(dto, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/conversation/{otherUserId}")
    public List<MessageResponseDTO> getConversation(
            @PathVariable UUID otherUserId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return messageService.getConversation(userDetails.getUsername(), otherUserId);
    }

    @GetMapping("/inbox")
    public List<MessageResponseDTO> inbox(@AuthenticationPrincipal UserDetails userDetails) {
        return messageService.getInbox(userDetails.getUsername());
    }
}
