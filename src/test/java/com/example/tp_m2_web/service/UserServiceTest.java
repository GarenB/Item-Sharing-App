package com.example.tp_m2_web.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.dto.UserCreateDTO;
import com.example.tp_m2_web.mapper.UserMapper;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;
    @Mock
    private PasswordEncoder encoder;
    @Mock
    private UserMapper mapper;
    @Mock
    private AnnouncementService announcementService;

    @InjectMocks
    private UserService userService;

    private UserEntity entity;
    private User domain;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        entity = new UserEntity();
        entity.setId(userId);
        entity.setUsername("testUser");
        entity.setPassword("rawPassword");
        entity.setFavoritesIds(new ArrayList<>());

        domain = new User("testUser", "test@test.com", "rawPassword", new ArrayList<>());
        domain.setId(userId);
    }

    @Test
    void create_ShouldHashPasswordAndSave() {
        UserCreateDTO dto = mock(UserCreateDTO.class);
        when(mapper.toDomain(dto)).thenReturn(domain);
        when(encoder.encode("rawPassword")).thenReturn("hashedPassword");
        when(repository.save(any())).thenReturn(entity);

        User result = userService.create(dto);

        assertNotNull(result);
        verify(encoder).encode("rawPassword");
        verify(repository).save(any());
    }

    @Test
    void findByUsername_ShouldReturnUser_WhenExists() {
        when(repository.findByUsername("testUser")).thenReturn(Optional.of(entity));

        Optional<User> result = userService.findByUsername("testUser");

        assertTrue(result.isPresent());
        assertEquals("testUser", result.get().getUsername());
    }

    @Test
    void toggleFavorite_ShouldAdd_WhenNotPresent() {
        UUID annId = UUID.randomUUID();
        when(repository.findByUsername("testUser")).thenReturn(Optional.of(entity));
        when(announcementService.findById(annId)).thenReturn(Optional.of(mock(Announcement.class)));

        userService.toggleFavorite("testUser", annId);

        assertTrue(entity.getFavoritesIds().contains(annId));
    }

    @Test
    void toggleFavorite_ShouldRemove_WhenAlreadyPresent() {
        UUID annId = UUID.randomUUID();
        entity.getFavoritesIds().add(annId);
        when(repository.findByUsername("testUser")).thenReturn(Optional.of(entity));
        when(announcementService.findById(annId)).thenReturn(Optional.of(mock(Announcement.class)));

        userService.toggleFavorite("testUser", annId);

        assertFalse(entity.getFavoritesIds().contains(annId));
    }

    @Test
    void update_ShouldSucceed_WhenOwner() {
        UserCreateDTO dto = mock(UserCreateDTO.class);
        when(repository.findById(userId)).thenReturn(Optional.of(entity));
        when(mapper.updateFromDto(eq(dto), any())).thenReturn(domain);
        when(repository.save(any())).thenReturn(entity);

        User result = userService.update(userId, dto, "testUser");

        assertNotNull(result);
        verify(repository).save(any());
    }

    @Test
    void update_ShouldThrowException_WhenNotOwner() {
        UserCreateDTO dto = mock(UserCreateDTO.class);
        when(repository.findById(userId)).thenReturn(Optional.of(entity));

        assertThrows(SecurityException.class, () -> {
            userService.update(userId, dto, "wrongUser");
        });
    }

    @Test
    void delete_ShouldCallRepository_WhenOwner() {
        when(repository.findById(userId)).thenReturn(Optional.of(entity));

        userService.delete(userId, "testUser");

        verify(repository).deleteById(userId);
    }

    @Test
    void toggleFavorite_ShouldThrowNotFound_WhenAnnouncementMissing() {
        UUID annId = UUID.randomUUID();
        when(repository.findByUsername("testUser")).thenReturn(Optional.of(entity));
        when(announcementService.findById(annId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            userService.toggleFavorite("testUser", annId);
        });
    }
}