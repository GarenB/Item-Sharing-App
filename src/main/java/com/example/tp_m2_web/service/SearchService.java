package com.example.tp_m2_web.service;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.model.SearchEntity;
import com.example.tp_m2_web.repository.SearchRepository;

@Service
public class SearchService {

    private final SearchRepository repository;

    public SearchService(SearchRepository repository) {
        this.repository = repository;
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

    public Search save(Search search) {
        Assert.notNull(search, "search cannot be null");
        return fromEntity(repository.save(toEntity(search)));
    }

    public void delete(UUID id) {
        Assert.notNull(id, "id cannot be null");
        repository.deleteById(id);
    }

    private SearchEntity toEntity(Search search) {
        if (search == null) return null;

        SearchEntity entity = new SearchEntity();
        entity.setId(search.getId());
        entity.setCondition(search.getCondition());
        entity.setKeywords(search.getKeywords());
        entity.setGeoZone(search.getGeoZone());
        entity.setDeliveryInPerson(search.isDeliveryInPerson());
        entity.setUserId(search.getUserId());
        entity.setNotificationEnabled(search.isNotificationEnabled());

        return entity;
    }

    private Search fromEntity(SearchEntity entity) {
        if (entity == null) return null;

        Search search = new Search(
                entity.getCondition(),
                entity.getKeywords(),
                entity.getGeoZone(),
                entity.isDeliveryInPerson(),
                entity.getUserId(),
                entity.isNotificationEnabled()
        );
        search.setId(entity.getId());
        return search;
    }
}

