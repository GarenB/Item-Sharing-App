package com.example.tp_m2_web.controller;

import java.security.Principal;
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
import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.MessageResponseDTO;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.DeliveryMethod;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;
import com.example.tp_m2_web.service.AnnouncementService;
import com.example.tp_m2_web.service.BundleService;
import com.example.tp_m2_web.service.SearchService;
import com.example.tp_m2_web.service.MessageService;

@Controller
public class WebController {

    private final AnnouncementService announcementService;
    private final UserRepository userRepository;
    private final SearchService searchService;
    private final BundleService bundleService;
    private final MessageService messageService;

    public WebController(AnnouncementService announcementService, SearchService searchService,
            UserRepository userRepository,
            BundleService bundleService, MessageService messageService) {
        this.announcementService = announcementService;
        this.userRepository = userRepository;
        this.searchService = searchService;
        this.bundleService = bundleService;
        this.messageService = messageService;
    }

    @GetMapping("/announcements")
    public String announcementsPage(
            @RequestParam(required = false) List<String> keywords,
            @RequestParam(required = false) Condition condition,
            @RequestParam(required = false) String geoZone,
            @RequestParam(required = false) DeliveryMethod deliveryMethod,
            Model model) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        model.addAttribute("announcements", announcementService.search(keywords, condition, geoZone, deliveryMethod));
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

    @GetMapping("/searches")
    public String mySearchesPage(Model model) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("savedSearches", searchService.findByUserId(user.getId()));
        model.addAttribute("activePage", "searches");

        return "searches";
    }

    @GetMapping("/searches/{searchId}")
    public String viewSavedSearch(
            @PathVariable UUID searchId,
            Model model) {

        Search savedSearch = searchService.findById(searchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        List<Announcement> results = announcementService.search(
                savedSearch.getKeywords(),
                savedSearch.getCondition(),
                savedSearch.getGeoZone(),
                savedSearch.getDeliveryMethod());

        model.addAttribute("announcements", results);
        model.addAttribute("savedSearch", savedSearch);
        model.addAttribute("conditions", Condition.values());

        var auth = SecurityContextHolder.getContext().getAuthentication();
        UserEntity user = userRepository.findByUsername(auth.getName()).orElse(null);
        model.addAttribute("currentUserId", user != null ? user.getId() : null);

        return "announcement-list";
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

    @GetMapping("/messages/inbox")
    public String inbox(Model model) {

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        List<MessageResponseDTO> messages = messageService.getInbox(username);

        model.addAttribute("messages", messages);
        return "messages-inbox";
    }

    @GetMapping("/messages/conversation/{otherUserId}")
    public String getConversationPage(@PathVariable UUID otherUserId, Model model) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        List<MessageResponseDTO> conversation = messageService.getConversation(username, otherUserId);

        model.addAttribute("otherUserId", otherUserId);
        model.addAttribute("conversation", conversation);
        model.addAttribute("currentUserId", userRepository.findByUsername(username)
                .map(UserEntity::getId)
                .orElse(null));
        model.addAttribute("otherUserUsername", userRepository.findById(otherUserId)
                .map(UserEntity::getUsername)
                .orElse(null));
        return "messages-conversation";
    }

}