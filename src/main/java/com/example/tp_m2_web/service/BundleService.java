package com.example.tp_m2_web.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.dto.BundleCreateDTO;
import com.example.tp_m2_web.model.AnnouncementEntity;
import com.example.tp_m2_web.model.BundleEntity;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.AnnouncementRepository;
import com.example.tp_m2_web.repository.BundleRepository;
import com.example.tp_m2_web.repository.UserRepository;

@Service
public class BundleService {

    private final BundleRepository bundleRepository;
    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;

    public BundleService(BundleRepository bundleRepository,
            AnnouncementRepository announcementRepository,
            UserRepository userRepository) {
        this.bundleRepository = bundleRepository;
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Bundle createBundle(BundleCreateDTO dto, String username) {
        Assert.notNull(dto, "Bundle dto cannot be null");

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        Bundle bundle = new Bundle(user.getId());

        for (UUID annId : dto.announcementIds()) {

            AnnouncementEntity annEntity = announcementRepository.findById(annId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + annId));

            Announcement annDomain = new Announcement();
            annDomain.setId(annEntity.getId());
            annDomain.setUserId(annEntity.getUserId());

            bundle.addAnnouncement(annDomain);
        }

        BundleEntity bundleEntity = toEntity(bundle);

        BundleEntity savedBundle = bundleRepository.save(bundleEntity);

        return fromEntity(savedBundle);
    }

    @Transactional(readOnly = true)
    public Bundle findById(UUID bundleId) {
        return bundleRepository.findById(bundleId)
                .map(this::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Bundle not found: " + bundleId));
    }

    private Bundle fromEntity(BundleEntity entity) {
        if (entity == null)
            return null;

        Bundle domain = new Bundle(entity.getUserId());
        domain.setId(entity.getId());

        if (entity.getAnnouncements() != null) {
            for (AnnouncementEntity annEntity : entity.getAnnouncements()) {
                Announcement ann = new Announcement();
                ann.setId(annEntity.getId());
                ann.setTitle(annEntity.getTitle());
                ann.setDescription(annEntity.getDescription());
                ann.setCondition(annEntity.getCondition());
                ann.setKeywords(annEntity.getKeywords());
                ann.setPublicationDate(annEntity.getPublicationDate());
                ann.setGeoZone(annEntity.getGeoZone());
                ann.setDeliveryInPerson(annEntity.getDeliveryInPerson());
                ann.setUserId(annEntity.getUserId());
                domain.addAnnouncement(ann);
            }
        }

        return domain;
    }

    private BundleEntity toEntity(Bundle domain) {
        if (domain == null)
            return null;

        BundleEntity entity;

        if (domain.getId() != null) {
            entity = bundleRepository.findById(domain.getId())
                    .orElse(new BundleEntity());
        } else {
            entity = new BundleEntity();
        }

        entity.setUserId(domain.getUserId());

        entity.getAnnouncements().clear();

        for (Announcement ann : domain.getAnnouncements()) {
            AnnouncementEntity annEntity = announcementRepository.findById(ann.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Announcement not found: " + ann.getId()));

            annEntity.setBundle(entity);
            entity.getAnnouncements().add(annEntity);
        }

        return entity;
    }

    @Transactional(readOnly = true)
    public List<Bundle> findAll() {
        return StreamSupport
                .stream(bundleRepository.findAll().spliterator(), false)
                .map(this::fromEntity)
                .collect(Collectors.toList());
    }

}
