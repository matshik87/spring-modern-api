package com.modernapi.chpt04.service;

import com.modernapi.chpt04.config.AbstractDBConfig;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.repository.CardRepository;
import com.modernapi.chpt04.repository.UserRepository;
import com.modernapi.chpt04.utils.CardObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import com.modernapi.model.dto.CardDto;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = {AbstractDBConfig.DBInitialization.class})
@Transactional
class CardServiceIT extends AbstractDBConfig {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CardRepository repository;
    @Autowired
    private UserService userService;
    @Autowired
    private CardService service;
    private String customerId;

    @BeforeEach
    void setup() {
        Optional<UserDetailsEntity> user = userService.createUser(UserDetailsObjects.getAddJoeDoeDto());
        user.ifPresent(entity -> customerId = entity.getId().toString());
    }

    @AfterEach
    void clean() {
        repository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void retrieveAll_whenNoCards_thenEmptyListIsReturned() {
        //given
        //when
        Iterable<CardEntity> result = service.retrieveAll();

        //then
        assertThat(result).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 10, 15})
    void retrieveAll_whenThereAreCards_thenAllItemsAllReturned(int expectedSize) {
        //given
        List<CardEntity> dummyCards = CardObjects.getDummyCards(expectedSize);
        List<CardEntity> cards = dummyCards.stream().map(this::persistCard).collect(Collectors.toList());

        //when
        Iterable<CardEntity> result = service.retrieveAll();

        //then
        assertThat(result).isNotEmpty()
                .hasSize(expectedSize)
                .containsAll(cards);
    }

    @Test
    void register_whenUserIdDoesNotExist_thenExceptionIsThrown() {
        //given
        CardDto dummyCard = CardObjects.getAddCardDto();
        //when
        //then
        assertThatThrownBy(() -> service.register(dummyCard)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(String.format("Error: 'user' identified by %s could not be found.", dummyCard.getUserId()));
    }


    @Test
    void register_whenUserIdExist_thenCardIsPersisted() {
        //given
        CardDto dummyCard = CardObjects.getAddCardDto();
        UUID userId = userService.createUser(UserDetailsObjects.getAddJoeDoeDto()).get().getId();
        dummyCard.setUserId(userId.toString());

        //when
        Optional<CardEntity> result = service.register(dummyCard);

        //then
        assertThat(result).isNotEmpty()
                .get()
                .satisfies(new Condition<>(card -> userId.equals(card.getUser().getId()), "User id is different that expected"));
    }

    @Test
    void retrieveById_whenCardIdExists_thenCardIsReturned() {
        //given
        UUID cardId = persistCard(CardObjects.getCardEntity(null, customerId)).getId();

        //when
        Optional<CardEntity> result = service.retrieveById(cardId.toString());

        //then
        assertThat(result).isNotEmpty()
                .satisfies(new Condition<>(entity -> cardId.equals(entity.get().getId()), "Card Id %s was not found", cardId));
    }

    @Test
    void retrieveById_whenCardIdDoesNotExist_thenEmptyOptionalIsReturned() {
        //given
        String cardId = UUID.randomUUID().toString();

        //when
        Optional<CardEntity> result = service.retrieveById(cardId);

        //then
        assertThat(result).isEmpty();
    }

    @Test
    void deleteById_whenCardIdExists_thenCardIsRemoved() {
        //given
        CardEntity cardEntity = persistCard(CardObjects.getCardEntity(null, UUID.randomUUID().toString()));
        UUID cardId = cardEntity.getId();

        //when
        service.deleteById(cardId.toString());

        //then
        assertThat(repository.existsById(UUID.randomUUID())).isFalse();
    }

    @Test
    void deleteById_whenCardIdDoesNotExist_thenNothingHappens() {
        //given
        UUID cardId = UUID.randomUUID();

        //when
        service.deleteById(cardId.toString());

        //then
        assertThat(repository.existsById(UUID.randomUUID())).isFalse();
    }


    CardEntity persistCard(CardEntity entity) {
        UserDetailsEntity userEntity = userRepository.save(entity.getUser());
        entity.setUser(userEntity);
        return repository.save(entity);
    }
}