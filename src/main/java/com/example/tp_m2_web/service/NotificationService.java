package com.example.tp_m2_web.service;

import java.util.List;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.model.DeliveryMethod;
import com.example.tp_m2_web.model.SearchEntity;
import com.example.tp_m2_web.repository.SearchRepository;
import com.example.tp_m2_web.repository.UserRepository;

@Service
public class NotificationService {

    private final SearchRepository searchRepository;
    private final JavaMailSender mailSender;
    private final UserRepository userRepository;

    public NotificationService(SearchRepository searchRepository, JavaMailSender mailSender, UserRepository userRepository) {
        this.searchRepository = searchRepository;
        this.mailSender = mailSender;
        this.userRepository = userRepository;
    }

    public void processNewAnnouncement(Announcement announcement) {
        List<SearchEntity> activeSearchEntities = searchRepository.findByNotificationEnabledTrue();

        for (SearchEntity s : activeSearchEntities) {
            if (isMatch(announcement, s)) {
                userRepository.findById(s.getUserId()).ifPresent(user -> {
                    sendEmail(user.getEmail(), announcement);
                });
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

    private void sendEmail(String toEmail, Announcement a) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("New Match: " + a.getTitle());
            message.setText("Hello! A new item matches your saved search: " + a.getTitle() + 
                            "\nLink: http://localhost:8080/announcements/" + a.getId());
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send email to " + toEmail + ": " + e.getMessage());
        }
    }
}