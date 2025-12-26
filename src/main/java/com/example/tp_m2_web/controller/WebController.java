package com.example.tp_m2_web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}
