package com.example.tp_m2_web.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.example.tp_m2_web.model.AnnonceEntity;
import com.example.tp_m2_web.repository.AnnonceRepository;

@RestController
@RequestMapping("/annonces")
public class AnnonceController {
    private final AnnonceRepository annonceRepository;

    public AnnonceController(AnnonceRepository annonceRepository) {
        this.annonceRepository = annonceRepository;
    }

    @GetMapping
    public List<AnnonceEntity> getAllAnnonces() {
        return annonceRepository.findAll();
    }

    @PostMapping
    public AnnonceEntity createAnnonce(@RequestBody AnnonceEntity annonce) {
        return annonceRepository.save(annonce);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnnonce(@PathVariable UUID id) {
        if (!annonceRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        annonceRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
