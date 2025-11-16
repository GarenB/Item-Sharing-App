package com.example.tp_m2_web.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tp_m2_web.model.AnnouncementEntity;

public interface AnnouncementRepository extends JpaRepository<AnnouncementEntity, UUID> {

}
