package com.example.tp_m2_web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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

import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.dto.BundleCreateDTO;
import com.example.tp_m2_web.dto.BundleResponseDTO;
import com.example.tp_m2_web.mapper.BundleMapper;
import com.example.tp_m2_web.service.BundleService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(BundleController.class)
@AutoConfigureMockMvc(addFilters = false)
class BundleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BundleService bundleService;

    @MockitoBean
    private BundleMapper bundleMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    class Create {
        @Test
        @WithMockUser(username = "testuser")
        void createBundle_ShouldReturn201() throws Exception {
            UUID bundleId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            BundleCreateDTO dto = new BundleCreateDTO(List.of(UUID.randomUUID()));
            Bundle bundle = mock(Bundle.class);

            BundleResponseDTO response = new BundleResponseDTO(bundleId, userId, List.of());

            when(bundleService.createBundle(any(), anyString())).thenReturn(bundle);
            when(bundleMapper.toDTO(bundle)).thenReturn(response);

            mockMvc.perform(post("/api/bundles")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(bundleId.toString()))
                    .andExpect(jsonPath("$.userId").value(userId.toString()));

            verify(bundleService).createBundle(any(), eq("testuser"));
        }

        @Test
        @WithMockUser
        void createBundle_ShouldReturn400_WhenAnnouncementIdsEmpty() throws Exception {
            BundleCreateDTO invalidDto = new BundleCreateDTO(List.of());

            mockMvc.perform(post("/api/bundles")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidDto)))
                    .andExpect(status().isBadRequest());

            verify(bundleService, never()).createBundle(any(), anyString());
        }
    }

    @Nested
    class Find {
        @Test
        void getBundle_ShouldReturn200_WhenExists() throws Exception {
            UUID id = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Bundle bundle = mock(Bundle.class);
            BundleResponseDTO response = new BundleResponseDTO(id, userId, List.of());

            when(bundleService.findById(id)).thenReturn(bundle);
            when(bundleMapper.toDTO(bundle)).thenReturn(response);

            mockMvc.perform(get("/api/bundles/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString()))
                    .andExpect(jsonPath("$.userId").value(userId.toString()));
        }

        @Test
        void findAll_ShouldReturnList() throws Exception {
            when(bundleService.findAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/bundles"))
                    .andExpect(status().isOk());

            verify(bundleService).findAll();
        }
    }
}