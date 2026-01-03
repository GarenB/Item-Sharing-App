package com.example.tp_m2_web.controller;

import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.dto.AnnouncementResponseDTO;
import com.example.tp_m2_web.mapper.AnnouncementMapper;
import com.example.tp_m2_web.service.AnnouncementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService service;
    private final AnnouncementMapper mapper;

    public AnnouncementController(AnnouncementService service, AnnouncementMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public Iterable<AnnouncementResponseDTO> findAll(
        @RequestParam(required = false) List<String> keywords,
        @RequestParam(required = false) com.example.tp_m2_web.model.Condition condition,
        @RequestParam(required = false) String geoZone,
        @RequestParam(required = false) com.example.tp_m2_web.model.DeliveryMethod deliveryMethod
    ) {
        return StreamSupport.stream(service.search(keywords, condition, geoZone, deliveryMethod).spliterator(), false)
                .map(mapper::toDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public AnnouncementResponseDTO findById(@PathVariable UUID id) {
        return service.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Announcement not found"));
    }

    @PostMapping
    public ResponseEntity<AnnouncementResponseDTO> create(@RequestBody @Valid AnnouncementCreateDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        Announcement created = service.create(dto, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnnouncementResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid AnnouncementCreateDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        Announcement updated = service.update(id, dto, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.OK).body(mapper.toDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UserDetails userDetails) {
        service.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
