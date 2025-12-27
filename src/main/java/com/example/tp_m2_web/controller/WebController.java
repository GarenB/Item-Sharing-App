package com.example.tp_m2_web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.service.AnnouncementService;

@Controller
public class WebController {

    private final AnnouncementService announcementService;

    public WebController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping("/announcements")
    public String announcementsPage(Model model) {
        model.addAttribute("announcements", announcementService.findAll());
        return "announcement-list";
    }

    @GetMapping("/announcements/new")
    public String createAnnouncementForm(Model model) {
        model.addAttribute("announcement", new Announcement());
        model.addAttribute("conditions", Condition.values());
        return "create-announcement-form";
    }
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}
