package com.example.tp_m2_web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.dto.MessageResponseDTO;
import com.example.tp_m2_web.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(MessageController.class)
@AutoConfigureMockMvc(addFilters = false)
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MessageService messageService;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    class Send {
        @Test
        @WithMockUser(username = "senderUser")
        void sendMessage_ShouldReturn201() throws Exception {
            UUID receiverId = UUID.randomUUID();
            UUID senderId = UUID.randomUUID();
            MessageCreateDTO createDTO = new MessageCreateDTO(receiverId, "Hello there!");

            MessageResponseDTO responseDTO = new MessageResponseDTO(
                    UUID.randomUUID(),
                    senderId,
                    receiverId,
                    "senderUser",
                    "receiverUser",
                    "Hello there!",
                    LocalDateTime.now());

            when(messageService.sendMessage(any(MessageCreateDTO.class), eq("senderUser")))
                    .thenReturn(responseDTO);

            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createDTO)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.content").value("Hello there!"))
                    .andExpect(jsonPath("$.senderUsername").value("senderUser"));

            verify(messageService).sendMessage(any(), eq("senderUser"));
        }
    }

    @Nested
    class Retrieval {
        @Test
        @WithMockUser(username = "currentUser")
        void getConversation_ShouldReturnList() throws Exception {
            UUID otherId = UUID.randomUUID();
            when(messageService.getConversation(eq("currentUser"), eq(otherId)))
                    .thenReturn(List.of());

            mockMvc.perform(get("/api/messages/conversation/{otherUserId}", otherId))
                    .andExpect(status().isOk());

            verify(messageService).getConversation("currentUser", otherId);
        }

        @Test
        @WithMockUser(username = "currentUser")
        void inbox_ShouldReturnList() throws Exception {
            when(messageService.getInbox("currentUser")).thenReturn(List.of());

            mockMvc.perform(get("/api/messages/inbox"))
                    .andExpect(status().isOk());

            verify(messageService).getInbox("currentUser");
        }
    }
}