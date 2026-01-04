package com.example.tp_m2_web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Optional;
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

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.SearchCreateDTO;
import com.example.tp_m2_web.dto.SearchResponseDTO;
import com.example.tp_m2_web.mapper.SearchMapper;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.DeliveryMethod;
import com.example.tp_m2_web.service.SearchService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(SearchController.class)
@AutoConfigureMockMvc(addFilters = false)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchService service;

    @MockitoBean
    private SearchMapper mapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    class Find {
        @Test
        void findAll_ShouldReturnList() throws Exception {
            when(service.findAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/searches"))
                    .andExpect(status().isOk());

            verify(service).findAll();
        }

        @Test
        void findById_ShouldReturnSearch_WhenExists() throws Exception {
            UUID id = UUID.randomUUID();
            Search search = mock(Search.class);
            SearchResponseDTO response = mock(SearchResponseDTO.class);

            when(service.findById(id)).thenReturn(Optional.of(search));
            when(mapper.toDTO(search)).thenReturn(response);

            mockMvc.perform(get("/api/searches/{id}", id))
                    .andExpect(status().isOk());
        }

        @Test
        void findById_ShouldReturn404_WhenNotFound() throws Exception {
            UUID id = UUID.randomUUID();
            when(service.findById(id)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/searches/{id}", id))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class Persistence {
        @Test
        @WithMockUser(username = "testuser")
        void create_ShouldReturn201() throws Exception {
            SearchCreateDTO dto = new SearchCreateDTO(
                    Condition.NEW,
                    List.of("keyword"),
                    "Paris",
                    DeliveryMethod.IN_PERSON,
                    true);
            Search created = mock(Search.class);
            SearchResponseDTO response = mock(SearchResponseDTO.class);

            when(service.create(any(), eq("testuser"))).thenReturn(created);
            when(mapper.toDTO(created)).thenReturn(response);

            mockMvc.perform(post("/api/searches")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isCreated());
        }

        @Test
        @WithMockUser(username = "testuser")
        void update_ShouldReturn200() throws Exception {
            UUID id = UUID.randomUUID();
            SearchCreateDTO dto = new SearchCreateDTO(
                    Condition.GOOD,
                    List.of("updated"),
                    "Lyon",
                    DeliveryMethod.IN_PERSON,
                    false);
            Search updated = mock(Search.class);
            SearchResponseDTO response = mock(SearchResponseDTO.class);

            when(service.update(eq(id), any(), eq("testuser"))).thenReturn(updated);
            when(mapper.toDTO(updated)).thenReturn(response);

            mockMvc.perform(put("/api/searches/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(username = "testuser")
        void delete_ShouldReturn204() throws Exception {
            UUID id = UUID.randomUUID();

            mockMvc.perform(delete("/api/searches/{id}", id))
                    .andExpect(status().isNoContent());

            verify(service).delete(id, "testuser");
        }
    }
}