package com.modernapi.chpt04.service;

import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.repository.CardRepository;
import com.modernapi.chpt04.utils.CardObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import com.modernapi.model.dto.CardDto;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
class CardServiceTest {
    @Mock
    private CardRepository repository;
    @Mock
    private UserService userService;
    @InjectMocks
    private CardServiceImpl service;

    @Test
    void retrieveAll_whenNoCards_thenEmptyListIsReturned() {
        //given
        when(repository.findAll()).thenReturn(List.of());

        //when
        Iterable<CardEntity> result = service.retrieveAll();

        //then
        assertThat(result).isEmpty();
        verify(repository).findAll();
    }


    @ParameterizedTest
    @ValueSource(ints = {5, 10, 15})
    void retrieveAll_whenThereAreCards_thenAllItemsAllReturned(int expectedSize) {
        //given
        when(repository.findAll()).thenReturn(CardObjects.getDummyCards(expectedSize));

        //when
        Iterable<CardEntity> result = service.retrieveAll();

        //then
        assertThat(result).isNotEmpty().hasSize(expectedSize);
        verify(repository).findAll();
    }

    @Test
    void register_whenUserIdDoesNotExist_thenExceptionIsThrown() {
        //given
        CardDto dummyCard = CardObjects.getAddCardDto();
        when(userService.getById(anyString())).thenReturn(Optional.empty());

        //when
        //then
        assertThatThrownBy(() -> service.register(dummyCard)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(String.format("Error: 'user' identified by %s could not be found.", dummyCard.getUserId()));
    }


    @Test
    void register_whenUserIdExist_thenCardIsPersisted() {
        //given
        CardDto dummyCard = CardObjects.getAddCardDto();

        when(userService.getById(anyString())).thenAnswer(answer -> {
            String argument = answer.getArgument(0, String.class);
            return Optional.of(UserDetailsObjects.getJoeDoeEntity(argument));
        });
        when(repository.save(ArgumentMatchers.any(CardEntity.class))).then(answer -> {
            CardEntity cardEntity = answer.getArgument(0, CardEntity.class);
            cardEntity.setId(UUID.randomUUID());
            return cardEntity;
        });

        //when
        Optional<CardEntity> result = service.register(dummyCard);

        //then
        assertThat(result).isNotEmpty();
        verify(userService).getById(dummyCard.getUserId());
        verify(repository).save(any(CardEntity.class));
    }

    @Test
    void retrieveById_whenCardIdExists_thenCardIsReturned() {
        //given
        CardObjects.getCardDto();
        UUID cardId = UUID.randomUUID();

        when(repository.findById(any(UUID.class))).thenAnswer(answer -> {
            UUID id = answer.getArgument(0, UUID.class);
            return Optional.of(CardObjects.getCardEntity(id.toString(), UUID.randomUUID().toString()));
        });

        //when
        Optional<CardEntity> result = service.retrieveById(cardId.toString());

        //then
        assertThat(result).isNotEmpty()
                .satisfies(new Condition<>(entity -> cardId.equals(entity.get().getId()), "Card Id %s was not found", cardId));
        verify(repository).findById(eq(UUID.fromString(cardId.toString())));
    }

    @Test
    void retrieveById_whenCardIdDoesNotExist_thenEmptyOptionalIsReturned() {
        //given
        CardObjects.getCardDto();
        String cardId = UUID.randomUUID().toString();

        when(repository.findById(any(UUID.class))).thenReturn(Optional.empty());

        //when
        Optional<CardEntity> result = service.retrieveById(cardId);

        //then
        assertThat(result).isEmpty();
        verify(repository).findById(eq(UUID.fromString(cardId)));
    }

    @Test
    void deleteById_whenCardIdExists_thenCardIsRemoved() {
        //given
        UUID cardId = UUID.randomUUID();
        when(repository.existsById(any(UUID.class))).thenReturn(true);

        //when
        service.deleteById(cardId.toString());

        //then
        verify(repository).existsById(eq(cardId));
        verify(repository).deleteById(eq(cardId));
    }

    @Test
    void deleteById_whenCardIdDoesNotExist_thenDeleteIsNotInvoked() {
        //given
        UUID cardId = UUID.randomUUID();
        when(repository.existsById(any(UUID.class))).thenReturn(false);

        //when
        service.deleteById(cardId.toString());

        //then
        verify(repository).existsById(eq(cardId));
        verify(repository, never()).deleteById(eq(cardId));
    }
}