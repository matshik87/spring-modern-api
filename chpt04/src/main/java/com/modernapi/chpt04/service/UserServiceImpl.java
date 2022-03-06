package com.modernapi.chpt04.service;

import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.repository.UserRepository;
import com.modernapi.model.dto.UserDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository repository;

    @Autowired
    public UserServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public void deleteById(String id) {
        UUID userId = getUserIdFromString(id);
        log.info("Removing user by id: {}", id);
        if (repository.existsById(userId)) {
            log.info("Removing user identified by {}.", id);
            repository.deleteById(userId);
        } else {
            log.info("User identified by {} was not found.", id);
        }
    }

    @Override
    public Optional<Iterable<AddressEntity>> getAddressesById(String id) {
        UUID userId = getUserIdFromString(id);
        log.info("Returning addresses for user {}.", id);
        return Optional.ofNullable(getUserEntityById(id, userId).getAddresses());
    }

    @Override
    public Iterable<UserDetailsEntity> getAll() {
        log.info("Returning all users");
        return repository.findAll();
    }

    @Override
    public Optional<CardEntity> getCardById(String id) {
        UUID userId = getUserIdFromString(id);
        log.info("Returning cards for user {}.", id);
        return Optional.ofNullable(getUserEntityById(id, userId).getCard());
    }

    @Override
    public Optional<UserDetailsEntity> getById(String id) {
        log.info("Retrieving user by id: {}.", id);
        return repository.findById(getUserIdFromString(id));
    }

    @Override
    public Optional<UserDetailsEntity> createUser(UserDto userDto) {
        log.info("Creating user: {}", userDto);
        return Optional.of(repository.save(UserDetailsEntity.toEntity(userDto)));
    }

    private UserDetailsEntity getUserEntityById(String id, UUID userId) {
        return repository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.USER, id));
    }

    private UUID getUserIdFromString(String id) {
        return UUID.fromString(id);
    }
}
