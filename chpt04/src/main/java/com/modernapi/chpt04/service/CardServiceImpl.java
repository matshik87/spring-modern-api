package com.modernapi.chpt04.service;

import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.repository.CardRepository;
import com.modernapi.model.dto.CardDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class CardServiceImpl implements CardService {
    private final CardRepository repository;
    private final UserService userService;

    @Autowired
    public CardServiceImpl(CardRepository repository, UserService userService) {
        this.repository = repository;
        this.userService = userService;
    }

    @Override
    public Iterable<CardEntity> retrieveAll() {
        log.info("Retrieving all cards");
        return repository.findAll();
    }

    @Override
    public Optional<CardEntity> register(CardDto cardDto) {
        log.info("Registering new card: {}", cardDto);
        UserDetailsEntity userDetailsEntity = userService.getById(cardDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.USER, cardDto.getUserId()));
        return Optional.of(repository.save(CardEntity.toEntity(cardDto, userDetailsEntity)));
    }

    @Override
    public Optional<CardEntity> retrieveById(String id) {
        log.info("Retrieving Card by id: {}", id);
        return repository.findById(UUID.fromString(id));
    }

    @Override
    public void deleteById(String id) {
        UUID cardId = UUID.fromString(id);
        if (repository.existsById(cardId)) {
            log.info("Card identified by {} was found. Deletion on the way.", id);
            repository.deleteById(cardId);
        } else {
            log.info("Card identified by {} was not found.", id);
        }
    }

}
