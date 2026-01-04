package com.example.tp_m2_web.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.MessageCreateDTO;
import com.example.tp_m2_web.model.DeliveryMethod;
import com.example.tp_m2_web.model.SearchEntity;
import com.example.tp_m2_web.repository.SearchRepository;
import com.example.tp_m2_web.repository.UserRepository;

@Service
public class NotificationService {

    private final SearchRepository searchRepository;
    private final UserRepository userRepository;
    private final MessageService messageService;

    public NotificationService(SearchRepository searchRepository, UserRepository userRepository, MessageService messageService) {
        this.searchRepository = searchRepository;
        this.userRepository = userRepository;
        this.messageService = messageService;
    }

    public void processNewAnnouncement(Announcement announcement) {
        List<SearchEntity> activeSearchEntities = searchRepository.findByNotificationEnabledTrue();

        for (SearchEntity s : activeSearchEntities) {
            if (isMatch(announcement, s)) {
                if (!s.getUserId().equals(announcement.getUserId())) {
                    userRepository.findById(s.getUserId()).ifPresent(user -> {
                        sendNotification(user.getId(), announcement, s.getId());
                    });
                }
            }else{
            }
        }
    }

    private boolean isMatch(Announcement a, SearchEntity s) {
        if (s.getCondition() != null && a.getCondition() != s.getCondition()) return false;

        if (s.getGeoZone() != null && !a.getGeoZone().equalsIgnoreCase(s.getGeoZone())) return false;

        if (s.getDeliveryMethod() != null) {
            boolean announcementIsInPerson = a.getDeliveryInPerson();
            if (s.getDeliveryMethod() == DeliveryMethod.IN_PERSON && !announcementIsInPerson) return false;
            if (s.getDeliveryMethod() == DeliveryMethod.SHIPPED && announcementIsInPerson) return false;
        }

        List<String> searchKeywords = s.getKeywords();
        
        if (searchKeywords == null || searchKeywords.isEmpty() || searchKeywords.stream().allMatch(String::isBlank)) {
            return true;
        }

        return searchKeywords.stream()
                .filter(kw -> kw != null && !kw.isBlank())
                .allMatch(searchWord -> a.getKeywords().stream()
                        .anyMatch(announcementWord -> 
                            announcementWord.equalsIgnoreCase(searchWord.trim())));
    }

private void sendNotification(UUID userId, Announcement a, UUID searchId) {
    try {
        String announcementUrl = "http://localhost:8080/announcements/" + a.getId();
        String searchUrl = "http://localhost:8080/searches/" + searchId;

        String systemContent = "<strong>New Match!</strong><br/>" +
                               "A new item matches your search. " + 
                               "<a href='" + searchUrl + "'>Click here to view your saved search</a>.<br/><br/>" +
                               "<a href='" + announcementUrl + "'>Click here to view the new announcement: " + a.getTitle() + "</a>.";

        MessageCreateDTO notificationDto = new MessageCreateDTO(userId, systemContent);
        
        messageService.sendNotificationMessage(notificationDto);
        
    } catch (Exception e) {
        System.err.println("Failed to send internal notification to user " + userId + ": " + e.getMessage());
    }
}
}