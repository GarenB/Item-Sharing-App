package com.example.tp_m2_web.repository;

import com.example.tp_m2_web.model.BundleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BundleRepository extends JpaRepository<BundleEntity, UUID> {
    List<BundleEntity> findByUserId(UUID userId);
}