package com.example.tp_m2_web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.tp_m2_web.dto.UserCreateDTO;
import com.example.tp_m2_web.exception.UserAlreadyExistsException;
import com.example.tp_m2_web.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    class Create {
        @Test
        void mustReturn400WhenNoName() throws Exception {
            var user = new UserCreateDTO("", "email@example.com", "password123");
            var json = objectMapper.writeValueAsString(user);

            mockMvc.perform(post("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isBadRequest());

            verify(service, never()).save(any());
        }

        @Test
        void mustReturn409WhenUserAlreadyExists() throws Exception {
            var user = new UserCreateDTO("Jane Doe", "jane@example.com", "securepwd");
            var json = objectMapper.writeValueAsString(user);
            
            doThrow(new UserAlreadyExistsException()).when(service).save(any());

            mockMvc.perform(post("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isConflict());

            verify(service, times(1)).save(any());
        }
    }
}
