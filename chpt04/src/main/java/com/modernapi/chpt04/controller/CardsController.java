package com.modernapi.chpt04.controller;

import com.modernapi.chpt04.controller.handler.ResourceNotCreatedException;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.service.CardService;
import com.modernapi.model.dto.CardDto;
import com.modernapi.model.dto.groups.CreationCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@RestController
@RequestMapping("cards")
@Validated
public class CardsController {
    private final CardService cardService;

    @Autowired
    public CardsController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    ResponseEntity<List<CardDto>> getAllCards() {
        log.info("Retrieving all cards");
        return ResponseEntity.ok(StreamSupport.stream(cardService.retrieveAll().spliterator(), false)
                .map(CardEntity::toDto).collect(Collectors.toList()));
    }

    @PostMapping
    ResponseEntity<CardDto> createCard(@RequestBody @Validated({CreationCheck.class}) CardDto addCardDto) {
        log.info("Creating card: {}", addCardDto);
        return ResponseEntity.ok(cardService.register(addCardDto)
                .map(CardEntity::toDto)
                .orElseThrow(() -> new ResourceNotCreatedException(addCardDto)));
    }

    @GetMapping("{id}")
    ResponseEntity<CardDto> getCardByCardId(@PathVariable("id") @ValidUUID("cardId") String cardId) {
        log.info("Retrieving user's card identified by {}", cardId);
        return ResponseEntity.ok(cardService.retrieveById(cardId)
                .map(CardEntity::toDto)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.CARD, cardId)));
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void removeCardById(@PathVariable("id") @ValidUUID("card") String cardId) {
        log.info("Deleting card identified by {}", cardId);
        cardService.deleteById(cardId);
    }

}
