package com.example.tp_m2_web.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.dto.BundleCreateDTO;
import com.example.tp_m2_web.model.AnnouncementEntity;
import com.example.tp_m2_web.model.BundleEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.AnnouncementRepository;
import com.example.tp_m2_web.repository.BundleRepository;
import com.example.tp_m2_web.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class BundleServiceTest {

    @Mock
    private BundleRepository bundleRepository;
    @Mock
    private AnnouncementRepository announcementRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BundleService bundleService;

    private UserEntity user;
    private AnnouncementEntity announcement;
    private UUID announcementId;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setUsername("testUser");

        announcementId = UUID.randomUUID();
        announcement = new AnnouncementEntity();
        announcement.setId(announcementId);
        announcement.setUserId(user.getId());
    }

    @Test
    void createBundle_ShouldSucceed() {
        BundleCreateDTO dto = new BundleCreateDTO(List.of(announcementId));
        BundleEntity savedEntity = new BundleEntity();
        savedEntity.setId(UUID.randomUUID());
        savedEntity.setUserId(user.getId());
        savedEntity.setAnnouncements(Collections.emptyList());

        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(announcementRepository.findById(announcementId)).thenReturn(Optional.of(announcement));
        when(bundleRepository.save(any(BundleEntity.class))).thenReturn(savedEntity);

        Bundle result = bundleService.createBundle(dto, "testUser");

        assertNotNull(result);
        assertEquals(user.getId(), result.getUserId());
        verify(bundleRepository).save(any());
    }

    @Test
    void createBundle_ShouldThrowException_WhenUserNotFound() {
        BundleCreateDTO dto = new BundleCreateDTO(List.of(announcementId));
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            bundleService.createBundle(dto, "unknown");
        });
    }

    @Test
    void createBundle_ShouldThrowException_WhenAnnouncementNotFound() {
        BundleCreateDTO dto = new BundleCreateDTO(List.of(announcementId));
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(announcementRepository.findById(announcementId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            bundleService.createBundle(dto, "testUser");
        });
    }

    @Test
    void findById_ShouldReturnBundle_WhenExists() {
        UUID bundleId = UUID.randomUUID();
        BundleEntity entity = new BundleEntity();
        entity.setId(bundleId);
        entity.setUserId(user.getId());

        when(bundleRepository.findById(bundleId)).thenReturn(Optional.of(entity));

        Bundle result = bundleService.findById(bundleId);

        assertNotNull(result);
        assertEquals(bundleId, result.getId());
    }

    @Test
    void findById_ShouldThrowException_WhenNotFound() {
        UUID bundleId = UUID.randomUUID();
        when(bundleRepository.findById(bundleId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            bundleService.findById(bundleId);
        });
    }

    @Test
    void findAll_ShouldReturnList() {
        BundleEntity entity = new BundleEntity();
        entity.setUserId(user.getId());
        when(bundleRepository.findAll()).thenReturn(List.of(entity));

        List<Bundle> result = bundleService.findAll();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }
}