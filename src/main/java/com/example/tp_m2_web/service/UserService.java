package com.example.tp_m2_web.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.model.UserEntity;
import com.example.tp_m2_web.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public Optional<User> findById(UUID id) {
        Assert.notNull(id, "id cannot be null");
        return repository.findById(id).map(this::fromEntity);
    }

    public User save(User user) {
        Assert.notNull(user, "user cannot be null");
        user.setPassword(encoder.encode(user.getPassword()));
        return fromEntity(repository.save(toEntity(user)));
    }

    public void delete(UUID id) {
        Assert.notNull(id, "id cannot be null");
        repository.deleteById(id);
    }

    private UserEntity toEntity(User user) {
        if (user == null)
            return null;
        var entity = new UserEntity();
        entity.setUsername(user.getUsername());
        entity.setEmail(user.getEmail());
        entity.setPassword(user.getPassword());
        return entity;
    }

    private User fromEntity(UserEntity entity) {
        if (entity == null)
            return null;
        return new User(entity.getUsername(), entity.getEmail(), entity.getPassword());
    }
}
