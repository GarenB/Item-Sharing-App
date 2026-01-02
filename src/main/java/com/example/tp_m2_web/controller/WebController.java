package com.example.tp_m2_web.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;
import com.example.tp_m2_web.service.AnnouncementService;
import com.example.tp_m2_web.service.BundleService;

@Controller
public class WebController {

    private final AnnouncementService announcementService;
    private final UserRepository userRepository;
    private final BundleService bundleService;

    public WebController(AnnouncementService announcementService, UserRepository userRepository,
            BundleService bundleService) {
        this.announcementService = announcementService;
        this.userRepository = userRepository;
        this.bundleService = bundleService;
    }

    @GetMapping("/announcements")
    public String announcementsPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Condition condition,
            @RequestParam(required = false) String geoZone,
            Model model) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        model.addAttribute("announcements", announcementService.search(keyword, condition, geoZone));
        model.addAttribute("conditions", Condition.values());
        model.addAttribute("currentUserId", userRepository.findByUsername(username)
                .map(UserEntity::getId)
                .orElse(null));
        return "announcement-list";
    }

    @GetMapping("/announcements/new")
    public String createAnnouncementForm(Model model) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        model.addAttribute("announcement", new Announcement());
        model.addAttribute("conditions", Condition.values());
        model.addAttribute("currentUserId", userRepository.findByUsername(username)
                .map(UserEntity::getId)
                .orElse(null));
        return "create-announcement-form";
    }

    @GetMapping("/announcements/edit/{id}")
    public String editAnnouncementForm(@PathVariable("id") UUID id, Model model) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Announcement announcement = announcementService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Announcement not found"));
        model.addAttribute("announcement", announcement);
        model.addAttribute("conditions", Condition.values());
        model.addAttribute("currentUserId", userRepository.findByUsername(username)
                .map(UserEntity::getId)
                .orElse(null));
        return "edit-announcement-form";
    }

    @GetMapping("/login")
    public ResponseEntity<Void> login() {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/sign-up")
    public String signUpPage(Model model) {
        model.addAttribute("user", new UserEntity());
        return "user-sign-up-form";
    }

    @GetMapping("/search")
    public String searchPage(Model model) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        var userOpt = userRepository.findByUsername(username);

        model.addAttribute("activePage", "search");
        model.addAttribute("currentUserId", userOpt.map(UserEntity::getId).orElse(null));
        model.addAttribute("username", username);
        model.addAttribute("conditions", Condition.values());

        return "search";
    }

    @GetMapping("/bundles/new")
    public String createBundlePage(Model model) {

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        List<Announcement> announcements = announcementService.findAnnouncementsOfUser(username);

        model.addAttribute("announcements", announcements);
        model.addAttribute("currentUserId", userRepository.findByUsername(username)
                .map(UserEntity::getId)
                .orElse(null));
        return "create-bundle";
    }

    @GetMapping("/bundles")
    public String bundlesListPage(Model model) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        List<Bundle> bundles = bundleService.findAll();

        model.addAttribute("bundles", bundles);
        model.addAttribute("currentUserId", userRepository.findByUsername(username)
                .map(UserEntity::getId)
                .orElse(null));
        return "bundles-list";
    }

}