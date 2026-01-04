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
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.DeliveryMethod;
import com.example.tp_m2_web.model.SearchEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.SearchRepository;
import com.example.tp_m2_web.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private SearchRepository searchRepository;
    @Mock
    private JavaMailSender mailSender;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Announcement announcement;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setEmail("test@example.com");

        announcement = new Announcement(
                "Valid Title",
                "Description",
                Condition.NEW,
                List.of("java"),
                null,
                "Paris",
                true,
                UUID.randomUUID());
        announcement.setId(UUID.randomUUID());
    }

    @Test
    void processNewAnnouncement_ShouldSendEmail_WhenMatchFound() {
        SearchEntity search = new SearchEntity();
        search.setUserId(user.getId());
        search.setNotificationEnabled(true);
        search.setCondition(Condition.NEW);
        search.setGeoZone("Paris");
        search.setKeywords(List.of("java"));

        when(searchRepository.findByNotificationEnabledTrue()).thenReturn(List.of(search));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        notificationService.processNewAnnouncement(announcement);

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void processNewAnnouncement_ShouldNotSendEmail_WhenConditionMismatch() {
        SearchEntity search = new SearchEntity();
        search.setUserId(user.getId());
        search.setNotificationEnabled(true);
        search.setCondition(Condition.POOR);

        when(searchRepository.findByNotificationEnabledTrue()).thenReturn(List.of(search));

        notificationService.processNewAnnouncement(announcement);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void processNewAnnouncement_ShouldNotSendEmail_WhenGeoZoneMismatch() {
        SearchEntity search = new SearchEntity();
        search.setUserId(user.getId());
        search.setNotificationEnabled(true);
        search.setGeoZone("Lyon");

        when(searchRepository.findByNotificationEnabledTrue()).thenReturn(List.of(search));

        notificationService.processNewAnnouncement(announcement);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void processNewAnnouncement_ShouldNotSendEmail_WhenKeywordsMismatch() {
        SearchEntity search = new SearchEntity();
        search.setUserId(user.getId());
        search.setNotificationEnabled(true);
        search.setKeywords(List.of("python"));

        when(searchRepository.findByNotificationEnabledTrue()).thenReturn(List.of(search));

        notificationService.processNewAnnouncement(announcement);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void processNewAnnouncement_ShouldNotSendEmail_WhenDeliveryMethodMismatch() {
        SearchEntity search = new SearchEntity();
        search.setUserId(user.getId());
        search.setNotificationEnabled(true);
        search.setDeliveryMethod(DeliveryMethod.SHIPPED);

        when(searchRepository.findByNotificationEnabledTrue()).thenReturn(List.of(search));

        notificationService.processNewAnnouncement(announcement);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void processNewAnnouncement_ShouldWork_WhenUserNotFound() {
        SearchEntity search = new SearchEntity();
        search.setUserId(UUID.randomUUID());
        search.setNotificationEnabled(true);

        when(searchRepository.findByNotificationEnabledTrue()).thenReturn(List.of(search));
        when(userRepository.findById(any())).thenReturn(Optional.empty());

        notificationService.processNewAnnouncement(announcement);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
}