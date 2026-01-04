package com.example.tp_m2_web.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;
import com.example.tp_m2_web.service.*;

@WebMvcTest(WebController.class)
@AutoConfigureMockMvc(addFilters = false)
class WebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnnouncementService announcementService;
    @MockitoBean
    private SearchService searchService;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private BundleService bundleService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private MessageService messageService;

    private UserEntity mockUserEntity;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        mockUserEntity = new UserEntity();
        mockUserEntity.setId(userId);
        mockUserEntity.setUsername("testuser");
        mockUserEntity.setFavoritesIds(Collections.emptyList());
    }

    @Test
    void announcementsPage_ShouldReturnListView() throws Exception {
        mockMvc.perform(get("/announcements"))
                .andExpect(status().isOk())
                .andExpect(view().name("announcement-list"));
    }

    @Test
    void viewAnnouncement_ShouldReturnDetailView() throws Exception {
        UUID annId = UUID.randomUUID();
        Announcement ann = new Announcement();
        ann.setCondition(Condition.NEW);

        when(announcementService.findById(annId)).thenReturn(Optional.of(ann));

        mockMvc.perform(get("/announcements/{id}", annId))
                .andExpect(status().isOk())
                .andExpect(view().name("announcement-detail"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void editAnnouncementForm_ShouldReturnEditView() throws Exception {
        UUID annId = UUID.randomUUID();
        Announcement ann = new Announcement();
        ann.setCondition(Condition.NEW);

        when(announcementService.findById(annId)).thenReturn(Optional.of(ann));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUserEntity));

        mockMvc.perform(get("/announcements/edit/{id}", annId))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-announcement-form"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void mySearchesPage_ShouldReturnSearchesView() throws Exception {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUserEntity));
        when(searchService.findByUserId(userId)).thenReturn(List.of());

        mockMvc.perform(get("/searches"))
                .andExpect(status().isOk())
                .andExpect(view().name("searches"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void viewSavedSearch_ShouldReturnResults() throws Exception {
        UUID searchId = UUID.randomUUID();
        Search s = new Search();
        s.setKeywords(List.of("test"));

        when(searchService.findById(searchId)).thenReturn(Optional.of(s));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUserEntity));

        mockMvc.perform(get("/searches/{searchId}", searchId))
                .andExpect(status().isOk())
                .andExpect(view().name("announcement-list"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void inbox_ShouldReturnInboxView() throws Exception {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUserEntity));
        when(messageService.getInbox("testuser")).thenReturn(List.of());

        mockMvc.perform(get("/messages/inbox"))
                .andExpect(status().isOk())
                .andExpect(view().name("messages-inbox"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void getConversationPage_ShouldReturnConversation() throws Exception {
        UUID otherId = UUID.randomUUID();
        UserEntity other = new UserEntity();
        other.setUsername("other");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUserEntity));
        when(userRepository.findById(otherId)).thenReturn(Optional.of(other));
        when(messageService.getConversation(anyString(), any())).thenReturn(List.of());

        mockMvc.perform(get("/messages/conversation/{otherUserId}", otherId))
                .andExpect(status().isOk())
                .andExpect(view().name("messages-conversation"));
    }

    @Test
    void signUpPage_ShouldReturnForm() throws Exception {
        mockMvc.perform(get("/sign-up"))
                .andExpect(status().isOk())
                .andExpect(view().name("user-sign-up-form"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void getFavoritesPage_ShouldReturnFavorites() throws Exception {
        User u = new User("testuser", "test@test.com", "pass", List.of());
        u.setId(userId);

        when(userService.findById(userId)).thenReturn(Optional.of(u));
        when(announcementService.findAllByIds(any())).thenReturn(List.of());

        mockMvc.perform(get("/users/{userId}/favorites", userId))
                .andExpect(status().isOk())
                .andExpect(view().name("favorites"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void bundlesListPage_ShouldReturnBundles() throws Exception {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUserEntity));
        when(bundleService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/bundles"))
                .andExpect(status().isOk())
                .andExpect(view().name("bundles-list"));
    }
}