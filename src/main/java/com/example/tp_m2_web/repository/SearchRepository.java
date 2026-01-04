package com.example.tp_m2_web.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tp_m2_web.model.SearchEntity;

public interface SearchRepository extends JpaRepository<SearchEntity, UUID> {
    List<SearchEntity> findByUserId(UUID userId);
    List<SearchEntity> findByNotificationEnabledTrue();
}
