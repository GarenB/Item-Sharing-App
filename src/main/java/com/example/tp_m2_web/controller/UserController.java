package com.example.tp_m2_web.controller;

import java.util.UUID;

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

import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.dto.UserCreateDTO;
import com.example.tp_m2_web.dto.UserResponseDTO;
import com.example.tp_m2_web.mapper.UserMapper;
import com.example.tp_m2_web.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;
    private final UserMapper mapper;

    public UserController(UserService service, UserMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/{id}")
    public UserResponseDTO getUserById(@PathVariable UUID id) {
        return service.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> create(@RequestBody @Valid UserCreateDTO dto) {
        User created = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid UserCreateDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        User updated = service.update(id, dto, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.OK).body(mapper.toDTO(updated));
    }

    @PostMapping("/{id}/favorites/{announcementId}")
    public ResponseEntity<Void> toggleFavorite(@PathVariable UUID id, @PathVariable UUID announcementId, @AuthenticationPrincipal UserDetails userDetails) {
        service.toggleFavorite(userDetails.getUsername(), announcementId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UserDetails userDetails) {
        service.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
