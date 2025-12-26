package com.example.tp_m2_web.controller;

import java.util.UUID;
import java.util.stream.StreamSupport;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.dto.AnnouncementResponseDTO;
import com.example.tp_m2_web.mapper.AnnouncementMapper;
import com.example.tp_m2_web.service.AnnouncementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService service;

    public AnnouncementController(AnnouncementService service) {
        this.service = service;
    }

    @GetMapping
    public Iterable<AnnouncementResponseDTO> findAll() {
        return StreamSupport.stream(service.findAll().spliterator(), false)
                .map(AnnouncementMapper::toDTO)
                .toList();
    }

    // TODO GET ANNOUNCEMENT BY ID

    @PostMapping
    public ResponseEntity<AnnouncementResponseDTO> create(@RequestBody @Valid AnnouncementCreateDTO dto) {
        var domain = AnnouncementMapper.toDomain(dto);
        var saved = service.save(domain);
        var announcementResponse = AnnouncementMapper.toDTO(saved);
        return ResponseEntity.status(201).body(announcementResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
