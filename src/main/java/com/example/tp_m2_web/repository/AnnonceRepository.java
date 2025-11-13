package com.example.tp_m2_web.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tp_m2_web.model.AnnonceEntity;

public interface AnnonceRepository extends JpaRepository<AnnonceEntity, UUID> {

}
