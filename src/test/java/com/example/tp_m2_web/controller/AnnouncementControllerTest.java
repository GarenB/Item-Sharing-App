package com.example.tp_m2_web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.mapper.AnnouncementMapper;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;
import com.example.tp_m2_web.service.AnnouncementService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(AnnouncementController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AnnouncementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnnouncementService service;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AnnouncementMapper announcementMapper;

    private UserEntity mockUser() {
        UserEntity user = new UserEntity();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("password");
        return user;
    }

    @Nested
    class Create {
        @Test
        @WithMockUser(username = "testuser")
        void mustReturn201WhenAnnouncementIsCreated() throws Exception {
            var user = mockUser();
            var announcement = new AnnouncementCreateDTO(
                    "Lamp",
                    "Lamp description",
                    Condition.NEW,
                    List.of("keyword1", "keyword2"),
                    LocalDateTime.now(),
                    "Paris, France",
                    true);
            var json = objectMapper.writeValueAsString(announcement);
            when(userRepository.findByUsername(anyString())).thenReturn(java.util.Optional.of(user));
            when(service.create(any(), any())).thenReturn(Mockito.mock(Announcement.class));

            mockMvc.perform(post("/api/announcements")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isCreated());

            verify(service).create(any(), any());
        }

        @Test
        void mustReturn400WhenNoTitle() throws Exception {
            var announcement = new AnnouncementCreateDTO(
                    "",
                    "Some description",
                    Condition.NEW,
                    List.of("keyword1", "keyword2"),
                    LocalDateTime.now(),
                    "Paris, France",
                    true);
            var json = objectMapper.writeValueAsString(announcement);

            mockMvc.perform(post("/api/announcements")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isBadRequest());

            verify(service, never()).create(any(), any());
        }

        @Test
        void mustReturn400WhenConditionIsInvalid() throws Exception {
            String invalidJson = """
                    {
                        "title": "Lamp",
                        "description": "A nice lamp",
                        "condition": "INVALID_CONDITION",
                        "keywords": ["home", "lamp"],
                        "publicationDate": "2025-12-25T12:00:00",
                        "geozone": "Paris, France",
                        "deliveryInPersonOnly": true
                    }
                    """;

            mockMvc.perform(post("/api/announcements")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(invalidJson))
                    .andExpect(status().isBadRequest());

            verify(service, never()).create(any(), any());
        }

        @Nested
        class Find {
            @Test
            void findAll_ShouldReturnList() throws Exception {
                when(service.search(any(), any(), any(), any())).thenReturn(List.of());

                mockMvc.perform(get("/api/announcements"))
                        .andExpect(status().isOk());

                verify(service).search(any(), any(), any(), any());
            }

            @Test
            void findById_ShouldReturnAnnouncement_WhenExists() throws Exception {
                UUID id = UUID.randomUUID();
                Announcement announcement = mock(Announcement.class);
                com.example.tp_m2_web.dto.AnnouncementResponseDTO responseDTO = mock(
                        com.example.tp_m2_web.dto.AnnouncementResponseDTO.class);

                when(service.findById(id)).thenReturn(java.util.Optional.of(announcement));
                when(announcementMapper.toDTO(announcement)).thenReturn(responseDTO);

                mockMvc.perform(get("/api/announcements/{id}", id))
                        .andExpect(status().isOk());

                verify(service).findById(id);
            }

            @Test
            void findById_ShouldReturn404_WhenNotFound() throws Exception {
                UUID id = UUID.randomUUID();
                when(service.findById(id)).thenReturn(java.util.Optional.empty());

                mockMvc.perform(get("/api/announcements/{id}", id))
                        .andExpect(status().isNotFound());
            }
        }

        @Nested
        class Update {
            @Test
            @WithMockUser(username = "testuser")
            void mustReturn200WhenAnnouncementIsUpdated() throws Exception {
                UUID id = UUID.randomUUID();
                var announcementDto = new AnnouncementCreateDTO(
                        "Updated Lamp",
                        "New description",
                        Condition.GOOD,
                        List.of("updated"),
                        LocalDateTime.now(),
                        "Lyon",
                        false);
                var json = objectMapper.writeValueAsString(announcementDto);

                when(service.update(any(), any(), any())).thenReturn(mock(Announcement.class));

                mockMvc.perform(put("/api/announcements/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                        .andExpect(status().isOk());

                verify(service).update(eq(id), any(), any());
            }
        }

        @Nested
        class Delete {
            @Test
            @WithMockUser(username = "testuser")
            void mustReturn204WhenDeleted() throws Exception {
                UUID id = UUID.randomUUID();

                mockMvc.perform(delete("/api/announcements/{id}", id))
                        .andExpect(status().isNoContent());

                verify(service).delete(eq(id), anyString());
            }
        }
    }
}
