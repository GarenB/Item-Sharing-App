package com.example.tp_m2_web.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.server.ResponseStatusException;

import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.dto.UserCreateDTO;
import com.example.tp_m2_web.mapper.UserMapper;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final UserMapper mapper;

    public UserService(UserRepository repository, PasswordEncoder encoder, UserMapper mapper) {
        this.repository = repository;
        this.encoder = encoder;
        this.mapper = mapper;
    }

    public Optional<User> findById(UUID id) {
        Assert.notNull(id, "id cannot be null");
        return repository.findById(id).map(this::fromEntity);
    }

    public User create(UserCreateDTO dto) {
        Assert.notNull(dto, "dto cannot be null");
        User user = mapper.toDomain(dto);
        user.setPassword(encoder.encode(user.getPassword()));
        return fromEntity(repository.save(toEntity(user)));
    }

    private User verifyUserOwnership(UUID id, String username) {
        User existing = findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        if (!existing.getUsername().equals(username)) {
            throw new SecurityException("You can only update your own user");
        }
        return existing;
    }

    @Transactional
    public User update(UUID id, UserCreateDTO dto, String username) {
        Assert.notNull(dto, "dto cannot be null");
        User existing = verifyUserOwnership(id, username);
        User updated = mapper.updateFromDto(dto, existing);
        return fromEntity(repository.save(toEntity(updated)));
    }

    public void delete(UUID id, String username) {
        Assert.notNull(id, "id cannot be null");
        verifyUserOwnership(id, username);
        repository.deleteById(id);
    }

    private UserEntity toEntity(User user) {
        if (user == null) return null;
        var entity = new UserEntity();
        entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setEmail(user.getEmail());
        entity.setPassword(user.getPassword());
        return entity;
    }

    private User fromEntity(UserEntity entity) {
        if (entity == null)
            return null;
        User user = new User(entity.getUsername(), entity.getEmail(), entity.getPassword());
        user.setId(entity.getId());
        return user;
    }
}
