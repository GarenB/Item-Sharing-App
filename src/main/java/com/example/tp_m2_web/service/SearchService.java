package com.example.tp_m2_web.service;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.SearchCreateDTO;
import com.example.tp_m2_web.mapper.SearchMapper;
import com.example.tp_m2_web.model.SearchEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.SearchRepository;
import com.example.tp_m2_web.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class SearchService {

    private final SearchRepository repository;
    private final UserRepository userRepository;
    private final SearchMapper mapper;

    public SearchService(SearchRepository repository, UserRepository userRepository, SearchMapper mapper) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    public Optional<Search> findById(UUID id) {
        Assert.notNull(id, "id cannot be null");
        return repository.findById(id).map(this::fromEntity);
    }

    public Iterable<Search> findAll() {
        return StreamSupport
                .stream(repository.findAll().spliterator(), false)
                .map(this::fromEntity)
                .collect(Collectors.toList());
    }

    public Iterable<Search> findByUserId(UUID userId) {
    Assert.notNull(userId, "userId cannot be null");
    return repository.findByUserId(userId).stream()
            .map(this::fromEntity)
            .collect(Collectors.toList());
    }

    public Search create(SearchCreateDTO dto, String username) {
        Assert.notNull(dto, "dto cannot be null");
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Search search = mapper.toDomain(dto);
        search.setUserId(user.getId());
        return fromEntity(repository.save(toEntity(search)));
    }

    private Search verifySearchOwnership(UUID searchId, UUID userId) {
        Search existing = findById(searchId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        if (!existing.getUserId().equals(userId)) {
            throw new AccessDeniedException("Forbidden");
        }

        return existing;
    }

    @Transactional
    public Search update(UUID id, SearchCreateDTO dto, String username){
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Search existing = verifySearchOwnership(id, user.getId());
        Search updated = mapper.updateFromDto(dto, existing);
        return fromEntity(repository.save(toEntity(updated)));
    }

    public void delete(UUID id, String username) {
        Assert.notNull(id, "id cannot be null");
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        verifySearchOwnership(id, user.getId());
        repository.deleteById(id);
    }

    private SearchEntity toEntity(Search search) {
        if (search == null) return null;
        SearchEntity entity = new SearchEntity();
        entity.setId(search.getId());
        entity.setCondition(search.getCondition());
        entity.setKeywords(search.getKeywords());
        entity.setGeoZone(search.getGeoZone());
        entity.setDeliveryMethod(search.getDeliveryMethod());
        entity.setUserId(search.getUserId());
        entity.setNotificationEnabled(search.getNotificationEnabled());
        return entity;
    }

    private Search fromEntity(SearchEntity entity) {
        if (entity == null) return null;

        Search search = new Search(
                entity.getCondition(),
                entity.getKeywords(),
                entity.getGeoZone(),
                entity.getDeliveryMethod(),
                entity.getUserId(),
                entity.getNotificationEnabled()
        );
        search.setId(entity.getId());
        return search;
    }
}

