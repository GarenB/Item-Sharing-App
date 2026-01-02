package com.example.tp_m2_web.controller;

import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.dto.BundleCreateDTO;
import com.example.tp_m2_web.dto.BundleResponseDTO;
import com.example.tp_m2_web.mapper.BundleMapper;
import com.example.tp_m2_web.service.BundleService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.UUID;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/api/bundles")
public class BundleController {

    private final BundleService bundleService;
    private final BundleMapper bundleMapper;

    public BundleController(BundleService bundleService,
            BundleMapper bundleMapper) {
        this.bundleService = bundleService;
        this.bundleMapper = bundleMapper;
    }

    @PostMapping
    public ResponseEntity<BundleResponseDTO> createBundle(
            @Valid @RequestBody BundleCreateDTO dto, @AuthenticationPrincipal UserDetails userDetails) {

        Bundle bundle = bundleService.createBundle(
                dto, userDetails.getUsername());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bundleMapper.toDTO(bundle));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BundleResponseDTO> getBundle(@PathVariable UUID id) {
        Bundle bundle = bundleService.findById(id);
        return ResponseEntity.ok(bundleMapper.toDTO(bundle));
    }

    @GetMapping
    public Iterable<BundleResponseDTO> findAll() {
        return StreamSupport.stream(bundleService.findAll().spliterator(), false)
                .map(bundleMapper::toDTO)
                .toList();
    }

}
