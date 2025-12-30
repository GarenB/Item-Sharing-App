package com.example.tp_m2_web.service;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.model.AnnouncementEntity;
import com.example.tp_m2_web.repository.AnnouncementRepository;

@Service
public class AnnouncementService {
    private final AnnouncementRepository repository;

    public AnnouncementService(AnnouncementRepository repository) {
        this.repository = repository;
    }

    public Optional<Announcement> findById(UUID id) {
        Assert.notNull(id, "id cannot be null");
        return repository.findById(id).map(this::fromEntity);
    }

    public Iterable<Announcement> findAll() {
        return StreamSupport
                .stream(repository.findAll().spliterator(), false)
                .map(entity -> fromEntity(entity))
                .collect(Collectors.toList());
    }

    public Announcement save(Announcement announcement) {
        Assert.notNull(announcement, "announcement cannot be null");
        return fromEntity(repository.save(toEntity(announcement)));
    }

    public void delete(UUID id) {
        Assert.notNull(id, "id cannot be null");
        repository.deleteById(id);
    }

    protected AnnouncementEntity toEntity(Announcement announcement) {
        if (announcement == null)
            return null;
        var entity = new AnnouncementEntity();
        entity.setId(announcement.getId());
        entity.setTitle(announcement.getTitle());
        entity.setDescription(announcement.getDescription());
        entity.setCondition(announcement.getCondition());
        entity.setKeywords(announcement.getKeywords());
        entity.setGeoZone(announcement.getGeoZone());
        entity.setDeliveryInPerson(announcement.isDeliveryInPerson());
        entity.setUserId(announcement.getUserId());
        entity.setPublicationDate(announcement.getPublicationDate());
        return entity;
    }

    protected Announcement fromEntity(AnnouncementEntity entity) {
        if (entity == null)
            return null;
        Announcement announcement = new Announcement(
                entity.getTitle(),
                entity.getDescription(),
                entity.getCondition(),
                entity.getKeywords(),
                entity.getPublicationDate(),
                entity.getGeoZone(),
                entity.isDeliveryInPerson(),
                entity.getUserId());
        announcement.setId(entity.getId());
        return announcement;
    }
}