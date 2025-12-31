package com.example.tp_m2_web.controller;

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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.SearchCreateDTO;
import com.example.tp_m2_web.dto.SearchResponseDTO;
import com.example.tp_m2_web.mapper.SearchMapper;
import com.example.tp_m2_web.service.SearchService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/searches")
public class SearchController {

    private final SearchService service;
    private final SearchMapper mapper;

    public SearchController(SearchService service, SearchMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public Iterable<SearchResponseDTO> findAll() {
        return StreamSupport.stream(service.findAll().spliterator(), false)
                .map(mapper::toDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public SearchResponseDTO findById(@PathVariable UUID id) {
        return service.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Search not found"));
    }

    @PostMapping
    public ResponseEntity<SearchResponseDTO> create(@RequestBody @Valid SearchCreateDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        Search created = service.create(dto, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(created));
    }

    @PutMapping("/{id}")
        public ResponseEntity<SearchResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid SearchCreateDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        Search updated = service.update(id, dto, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.OK).body(mapper.toDTO(updated));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UserDetails userDetails) {
        service.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
