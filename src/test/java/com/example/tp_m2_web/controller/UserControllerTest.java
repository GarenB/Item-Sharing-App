package com.example.tp_m2_web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.dto.UserCreateDTO;
import com.example.tp_m2_web.exception.UserAlreadyExistsException;
import com.example.tp_m2_web.mapper.UserMapper;
import com.example.tp_m2_web.repository.UserRepository;
import com.example.tp_m2_web.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService service;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserRepository repository;

    @MockitoBean
    private UserMapper userMapper;

    @Nested
    class Create {
        @Test
        void mustReturn201WhenUserIsCreated() throws Exception {
            var user = new UserCreateDTO("Jane Doe", "jane@example.com", "securepwd");
            var json = objectMapper.writeValueAsString(user);

            when(service.create(any())).thenReturn(Mockito.mock(User.class));

            mockMvc.perform(post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isCreated());

            verify(service).create(any());
        }

        @Test
        void mustReturn400WhenNoName() throws Exception {
            var user = new UserCreateDTO("", "email@example.com", "password123");
            var json = objectMapper.writeValueAsString(user);

            mockMvc.perform(post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isBadRequest());

            verify(service, never()).create(any());
        }

        @Test
        void mustReturn409WhenUserAlreadyExists() throws Exception {
            var user = new UserCreateDTO("Jane Doe", "jane@example.com", "securepwd");
            var json = objectMapper.writeValueAsString(user);

            doThrow(new UserAlreadyExistsException()).when(service).create(any());

            mockMvc.perform(post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isConflict());

            verify(service, times(1)).create(any());
        }

        @Test
        void mustReturn415WhenContentTypeIsNotJson() throws Exception {
            mockMvc.perform(post("/api/users")
                    .contentType(MediaType.TEXT_PLAIN)
                    .content("hello"))
                    .andExpect(status().isUnsupportedMediaType());

            verify(service, never()).create(any());
        }

        @Test
        void mustReturn400WhenPasswordTooShort() throws Exception {
            var user = new UserCreateDTO("Jane Doe", "jane@example.com", "123");
            var json = objectMapper.writeValueAsString(user);

            mockMvc.perform(post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isBadRequest());

            verify(service, never()).create(any());
        }

        @Test
        void mustReturn400WhenEmailIsInvalid() throws Exception {
            var user = new UserCreateDTO("Jane Doe", "not-an-email", "securepwd");
            var json = objectMapper.writeValueAsString(user);

            mockMvc.perform(post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isBadRequest());

            verify(service, never()).create(any());
        }

        @Test
        void mustReturn400WhenBodyIsMissing() throws Exception {
            mockMvc.perform(post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());

            verify(service, never()).create(any());
        }

    }
}
