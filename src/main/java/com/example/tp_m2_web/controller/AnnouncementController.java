package com.example.tp_m2_web.controller;

import java.util.UUID;
import java.util.stream.StreamSupport;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.dto.AnnouncementResponseDTO;
import com.example.tp_m2_web.mapper.AnnouncementMapper;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;
import com.example.tp_m2_web.service.AnnouncementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService service;
    private final UserRepository userRepository;

    public AnnouncementController(AnnouncementService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    private Announcement verifyOwnership(UUID id) {
        var existing = service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Announcement not found"));

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserEntity user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (!existing.getUserId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to modify this announcement");
        }

        return existing;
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
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserEntity user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        var domain = AnnouncementMapper.toDomain(dto);
        domain.setUserId(user.getId());
        var saved = service.save(domain);
        var announcementResponse = AnnouncementMapper.toDTO(saved);
        return ResponseEntity.status(201).body(announcementResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnnouncementResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid AnnouncementCreateDTO dto) {
        var existing = verifyOwnership(id);      

        existing.setId(id);
        existing.setTitle(dto.title());
        existing.setDescription(dto.description());
        existing.setCondition(dto.condition());
        existing.setGeoZone(dto.geoZone());
        existing.setDeliveryInPerson(dto.isDeliveryInPerson());
        existing.setKeywords(dto.keywords());
        existing.setPublicationDate(existing.getPublicationDate());

        var updated = service.save(existing);
        return ResponseEntity.ok(AnnouncementMapper.toDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        verifyOwnership(id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
