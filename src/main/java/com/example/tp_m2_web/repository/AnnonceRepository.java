package com.example.tp_m2_web.repository;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import com.example.tp_m2_web.model.AnnonceEntity;

public interface AnnonceRepository extends CrudRepository<AnnonceEntity, UUID> {

}
