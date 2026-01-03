package com.example.tp_m2_web.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tp_m2_web.model.AnnouncementEntity;
import com.example.tp_m2_web.model.Condition;

public interface AnnouncementRepository extends JpaRepository<AnnouncementEntity, UUID> {
    @Query("SELECT a FROM AnnouncementEntity a WHERE " +
            "(:keyword IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:condition IS NULL OR a.condition = :condition) AND " +
            "(:geoZone IS NULL OR LOWER(a.geoZone) LIKE LOWER(CONCAT('%', :geoZone, '%')))")
    List<AnnouncementEntity> searchAnnouncements(
            @Param("keyword") String keyword,
            @Param("condition") Condition condition,
            @Param("geoZone") String geoZone);

    List<AnnouncementEntity> findByUserId(UUID userId);
}