package com.example.tp_m2_web.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.SearchEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.SearchRepository;
import com.example.tp_m2_web.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private SearchRepository searchRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private NotificationService notificationService;

    private UUID userId;
    private Announcement announcement;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        announcement = new Announcement();
        announcement.setId(UUID.randomUUID());
        announcement.setTitle("Velo");
        announcement.setKeywords(List.of("Velo"));
        announcement.setCondition(Condition.NEW);
        announcement.setGeoZone("Paris");
        announcement.setUserId(UUID.randomUUID());
        announcement.setDeliveryInPerson(true);
    }

    @Test
    void processNewAnnouncement_ShouldSendMessage_WhenMatchFound() {
        SearchEntity search = new SearchEntity();
        search.setId(UUID.randomUUID());
        search.setUserId(userId);
        search.setKeywords(List.of("Velo"));
        search.setCondition(Condition.NEW);
        search.setGeoZone("Paris");
        search.setNotificationEnabled(true);

        when(searchRepository.findByNotificationEnabledTrue()).thenReturn(List.of(search));
        when(userRepository.findById(userId)).thenReturn(Optional.of(new UserEntity()));

        notificationService.processNewAnnouncement(announcement);

        verify(messageService, times(1)).sendNotificationMessage(any(MessageCreateDTO.class));
    }

    @Test
    void processNewAnnouncement_ShouldNotSendMessage_WhenUserIsOwner() {
        SearchEntity search = new SearchEntity();
        search.setUserId(announcement.getUserId());
        search.setKeywords(List.of("Velo"));
        search.setNotificationEnabled(true);

        when(searchRepository.findByNotificationEnabledTrue()).thenReturn(List.of(search));

        notificationService.processNewAnnouncement(announcement);

        verify(messageService, never()).sendNotificationMessage(any());
    }
}