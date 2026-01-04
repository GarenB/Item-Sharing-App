package com.example.tp_m2_web.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.mapper.AnnouncementMapper;
import com.example.tp_m2_web.model.AnnouncementEntity;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.DeliveryMethod;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.AnnouncementRepository;
import com.example.tp_m2_web.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class AnnouncementService {
    private final AnnouncementRepository repository;
    private final AnnouncementMapper mapper;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AnnouncementService(AnnouncementRepository repository, AnnouncementMapper mapper, UserRepository userRepository, NotificationService notificationService) {
        this.repository = repository;
        this.mapper = mapper;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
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

public List<Announcement> search(List<String> keywords, Condition condition, String geoZone, DeliveryMethod deliveryMethod) {
    Iterable<AnnouncementEntity> entities = repository.searchAnnouncements(null, condition, geoZone);

    return StreamSupport.stream(entities.spliterator(), false)
            .map(this::fromEntity)
            .filter(a -> {
                if (deliveryMethod == null) return true;
                boolean searchCriteria = (deliveryMethod == DeliveryMethod.IN_PERSON); 
                return a.getDeliveryInPerson() == searchCriteria;
            })
            .filter(a -> {
                if (keywords == null || keywords.isEmpty() || keywords.stream().allMatch(String::isBlank)) {
                    return true;
                }
                
                return keywords.stream()
                        .filter(kw -> kw != null && !kw.isBlank())
                        .allMatch(searchWord -> a.getKeywords().stream()
                                .anyMatch(announcementWord -> 
                                    announcementWord.equalsIgnoreCase(searchWord.trim())));
            })
            .collect(Collectors.toList());
}

    public Announcement create(AnnouncementCreateDTO dto, String username) {
        Assert.notNull(dto, "Announcement dto cannot be null");
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Announcement announcement = mapper.toDomain(dto);
        announcement.setUserId(user.getId());
        Announcement created = fromEntity(repository.save(toEntity(announcement)));
        notificationService.processNewAnnouncement(created);
        return created;
    }

    private Announcement verifyAnnouncementOwnership(UUID announcementId, UUID userId) {
        Announcement existing = findById(announcementId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        if (!existing.getUserId().equals(userId)) {
            throw new AccessDeniedException("Forbidden");
        }

        return existing;
    }

    @Transactional
    public Announcement update(UUID id, AnnouncementCreateDTO dto, String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Announcement existing = verifyAnnouncementOwnership(id, user.getId());
        Announcement updated = mapper.updateFromDto(dto, existing);
        return fromEntity(repository.save(toEntity(updated)));
    }

    public void delete(UUID id, String username) {
        Assert.notNull(id, "id cannot be null");
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        verifyAnnouncementOwnership(id, user.getId());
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
        entity.setDeliveryInPerson(announcement.getDeliveryInPerson());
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
                entity.getDeliveryInPerson(),
                entity.getUserId());
        announcement.setId(entity.getId());
        return announcement;
    }

    public List<Announcement> findAnnouncementsOfUser(String username) {
        Assert.notNull(username, "username cannot be null");

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return repository.findByUserId(user.getId())
                .stream()
                .map(this::fromEntity)
                .collect(Collectors.toList());
    }

    public List<Announcement> findAllByIds(List<UUID> ids) {
        Assert.notNull(ids, "ids list cannot be null");
        
        if (ids.isEmpty()) {
            return List.of();
        }

        Iterable<AnnouncementEntity> entities = repository.findAllById(ids);

        return StreamSupport.stream(entities.spliterator(), false)
                .map(this::fromEntity)
                .collect(Collectors.toList());
    }

}