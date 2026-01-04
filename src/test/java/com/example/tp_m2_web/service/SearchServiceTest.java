package com.example.tp_m2_web.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.SearchCreateDTO;
import com.example.tp_m2_web.mapper.SearchMapper;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.DeliveryMethod;
import com.example.tp_m2_web.model.SearchEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.SearchRepository;
import com.example.tp_m2_web.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private SearchRepository repository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SearchMapper mapper;

    @InjectMocks
    private SearchService searchService;

    private UserEntity user;
    private SearchEntity entity;
    private Search domain;
    private UUID searchId;

    @BeforeEach
    void setUp() {
        searchId = UUID.randomUUID();
        user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setUsername("testUser");

        entity = new SearchEntity();
        entity.setId(searchId);
        entity.setUserId(user.getId());
        entity.setKeywords(List.of("test"));
        entity.setNotificationEnabled(true);

        domain = new Search(
                Condition.NEW,
                List.of("test"),
                "Paris",
                DeliveryMethod.IN_PERSON,
                user.getId(),
                true);
        domain.setId(searchId);
    }

    @Test
    void create_ShouldSucceed() {
        SearchCreateDTO dto = mock(SearchCreateDTO.class);
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(mapper.toDomain(dto)).thenReturn(domain);
        when(repository.save(any())).thenReturn(entity);

        Search result = searchService.create(dto, "testUser");

        assertNotNull(result);
        assertEquals(user.getId(), result.getUserId());
        verify(repository).save(any());
    }

    @Test
    void findById_ShouldReturnSearch_WhenExists() {
        when(repository.findById(searchId)).thenReturn(Optional.of(entity));

        Optional<Search> result = searchService.findById(searchId);

        assertTrue(result.isPresent());
        assertEquals(searchId, result.get().getId());
    }

    @Test
    void findByUserId_ShouldReturnList() {
        when(repository.findByUserId(user.getId())).thenReturn(List.of(entity));

        Iterable<Search> result = searchService.findByUserId(user.getId());

        assertNotNull(result);
        assertTrue(result.iterator().hasNext());
    }

    @Test
    void delete_ShouldSucceed_WhenUserIsOwner() {
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(repository.findById(searchId)).thenReturn(Optional.of(entity));

        searchService.delete(searchId, "testUser");

        verify(repository).deleteById(searchId);
    }

    @Test
    void delete_ShouldThrowAccessDenied_WhenUserIsNotOwner() {
        UserEntity stranger = new UserEntity();
        stranger.setId(UUID.randomUUID());
        stranger.setUsername("stranger");

        when(userRepository.findByUsername("stranger")).thenReturn(Optional.of(stranger));
        when(repository.findById(searchId)).thenReturn(Optional.of(entity));

        assertThrows(AccessDeniedException.class, () -> {
            searchService.delete(searchId, "stranger");
        });
    }

    @Test
    void update_ShouldSucceed() {
        SearchCreateDTO dto = mock(SearchCreateDTO.class);
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(repository.findById(searchId)).thenReturn(Optional.of(entity));
        when(mapper.updateFromDto(eq(dto), any())).thenReturn(domain);
        when(repository.save(any())).thenReturn(entity);

        Search result = searchService.update(searchId, dto, "testUser");

        assertNotNull(result);
        verify(repository).save(any());
    }

    @Test
    void create_ShouldThrowUnauthorized_WhenUserNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            searchService.create(mock(SearchCreateDTO.class), "unknown");
        });
    }

    @Test
    void delete_ShouldThrowNotFound_WhenSearchDoesNotExist() {
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(repository.findById(searchId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            searchService.delete(searchId, "testUser");
        });
    }
}