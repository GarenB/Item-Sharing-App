package com.example.tp_m2_web.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.model.AnnouncementEntity;
import com.example.tp_m2_web.model.BundleEntity;
import com.example.tp_m2_web.repository.AnnouncementRepository;
import com.example.tp_m2_web.repository.BundleRepository;

@Service
public class BundleService {

    private final BundleRepository bundleRepository;
    private final AnnouncementRepository announcementRepository;

    public BundleService(BundleRepository bundleRepository,
            AnnouncementRepository announcementRepository) {
        this.bundleRepository = bundleRepository;
        this.announcementRepository = announcementRepository;
    }

    @Transactional
    public Bundle createBundle(UUID userId, List<UUID> announcementIds) {
        Assert.notNull(userId, "userId cannot be null");
        Assert.notEmpty(announcementIds, "bundle must contain at least one announcement");

        BundleEntity bundleEntity = new BundleEntity();
        bundleEntity.setUserId(userId);

        for (UUID annId : announcementIds) {
            AnnouncementEntity annEntity = announcementRepository.findById(annId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Announcement not found: " + annId));

            if (!annEntity.getUserId().equals(userId)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Cannot add other user's announcement");
            }

            annEntity.setBundle(bundleEntity);
            bundleEntity.getAnnouncements().add(annEntity);
        }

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
                ann.setDeliveryInPerson(annEntity.isDeliveryInPerson());
                ann.setUserId(annEntity.getUserId());
                domain.addAnnouncement(ann);
            }
        }

        return domain;
    }
}
