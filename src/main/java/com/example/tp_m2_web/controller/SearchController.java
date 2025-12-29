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

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.SearchCreateDTO;
import com.example.tp_m2_web.dto.SearchResponseDTO;
import com.example.tp_m2_web.mapper.SearchMapper;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;
import com.example.tp_m2_web.service.SearchService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/searches")
public class SearchController {

    private final SearchService service;
    private final UserRepository userRepository;

    public SearchController(SearchService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Iterable<SearchResponseDTO> findAll() {
        return StreamSupport.stream(service.findAll().spliterator(), false)
                .map(SearchMapper::toDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public SearchResponseDTO findById(@PathVariable UUID id) {
        return service.findById(id)
                .map(SearchMapper::toDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Search not found"));
    }

    @PostMapping
    public ResponseEntity<SearchResponseDTO> create(@RequestBody @Valid SearchCreateDTO dto) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Search domain = SearchMapper.toDomain(dto);
        domain.setUserId(user.getId());

        Search saved = service.save(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(SearchMapper.toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SearchResponseDTO> update(
            @PathVariable UUID id,
            @RequestBody @Valid SearchCreateDTO dto
    ) {
        Search existing = service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Search not found"));

        existing.setCondition(dto.condition());
        existing.setKeywords(dto.keywords());
        existing.setGeoZone(dto.geoZone());
        existing.setDeliveryInPerson(dto.isDeliveryInPerson());
        existing.setNotificationEnabled(dto.isNotificationEnabled());

        Search updated = service.save(existing);
        return ResponseEntity.ok(SearchMapper.toDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!service.findById(id).isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Search not found");
        }
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
