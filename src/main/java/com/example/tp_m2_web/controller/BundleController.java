package com.example.tp_m2_web.controller;

import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.dto.BundleCreateDTO;
import com.example.tp_m2_web.dto.BundleResponseDTO;
import com.example.tp_m2_web.mapper.BundleMapper;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;
import com.example.tp_m2_web.service.BundleService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

import java.util.UUID;

@RestController
@RequestMapping("/api/bundles")
public class BundleController {

    private final BundleService bundleService;
    private final UserRepository userRepository;

    public BundleController(BundleService bundleService, UserRepository userRepository) {
        this.bundleService = bundleService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<BundleResponseDTO> createBundle(@Valid @RequestBody BundleCreateDTO dto) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        UserEntity user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        try {
            Bundle bundle = bundleService.createBundle(user.getId(), dto.announcementIds());

            return ResponseEntity.status(HttpStatus.CREATED).body(BundleMapper.toDTO(bundle));

        } catch (IllegalStateException | IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BundleResponseDTO> getBundle(@PathVariable UUID id) {
        Bundle bundle = bundleService.findById(id);
        return ResponseEntity.ok(BundleMapper.toDTO(bundle));
    }

}