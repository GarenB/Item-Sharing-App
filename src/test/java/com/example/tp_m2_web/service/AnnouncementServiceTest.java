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
import org.springframework.security.access.AccessDeniedException;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.mapper.AnnouncementMapper;
import com.example.tp_m2_web.model.AnnouncementEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.AnnouncementRepository;
import com.example.tp_m2_web.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AnnouncementServiceTest {

    @Mock
    private AnnouncementRepository repository;
    @Mock
    private AnnouncementMapper mapper;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AnnouncementService announcementService;

    private UserEntity user;
    private AnnouncementEntity entity;
    private UUID announcementId;

    @BeforeEach
    void setUp() {
        announcementId = UUID.randomUUID();
        user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setUsername("ownerUser");

        entity = new AnnouncementEntity();
        entity.setId(announcementId);
        entity.setUserId(user.getId());
        entity.setTitle("Valid Title");
        entity.setKeywords(List.of("java"));
        entity.setDeliveryInPerson(true);
    }

    @Test
    void create_ShouldSucceed() {
        AnnouncementCreateDTO dto = mock(AnnouncementCreateDTO.class);
        Announcement domain = new Announcement("Valid Title", "Desc", null, List.of("java"), null, "Paris", true,
                user.getId());

        when(userRepository.findByUsername("ownerUser")).thenReturn(Optional.of(user));
        when(mapper.toDomain(dto)).thenReturn(domain);
        when(repository.save(any())).thenReturn(entity);

        Announcement result = announcementService.create(dto, "ownerUser");

        assertNotNull(result);
        assertEquals("Valid Title", result.getTitle());
    }

    @Test
    void findById_ShouldReturnAnnouncement_WhenExists() {
        when(repository.findById(announcementId)).thenReturn(Optional.of(entity));

        Optional<Announcement> result = announcementService.findById(announcementId);

        assertTrue(result.isPresent());
        assertEquals("Valid Title", result.get().getTitle());
    }

    @Test
    void delete_ShouldSucceed_WhenUserIsOwner() {
        when(userRepository.findByUsername("ownerUser")).thenReturn(Optional.of(user));
        when(repository.findById(announcementId)).thenReturn(Optional.of(entity));

        announcementService.delete(announcementId, "ownerUser");

        verify(repository).deleteById(announcementId);
    }

    @Test
    void delete_ShouldThrowAccessDenied_WhenUserIsNotOwner() {
        UserEntity stranger = new UserEntity();
        stranger.setId(UUID.randomUUID());
        stranger.setUsername("stranger");

        when(userRepository.findByUsername("stranger")).thenReturn(Optional.of(stranger));
        when(repository.findById(announcementId)).thenReturn(Optional.of(entity));

        assertThrows(AccessDeniedException.class, () -> {
            announcementService.delete(announcementId, "stranger");
        });
    }

    @Test
    void search_ShouldFilterByKeywords() {
        when(repository.searchAnnouncements(any(), any(), any())).thenReturn(List.of(entity));

        List<Announcement> result = announcementService.search(List.of("java"), null, null, null);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void findAnnouncementsOfUser_ShouldReturnList() {
        when(userRepository.findByUsername("ownerUser")).thenReturn(Optional.of(user));
        when(repository.findByUserId(user.getId())).thenReturn(List.of(entity));

        List<Announcement> result = announcementService.findAnnouncementsOfUser("ownerUser");

        assertFalse(result.isEmpty());
        assertEquals("Valid Title", result.get(0).getTitle());
    }

    @Test
    void findAllByIds_ShouldReturnEmptyList_WhenIdsEmpty() {
        List<Announcement> result = announcementService.findAllByIds(Collections.emptyList());
        assertTrue(result.isEmpty());
    }
}