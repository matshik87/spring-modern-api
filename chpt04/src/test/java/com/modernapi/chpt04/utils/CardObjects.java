package com.modernapi.chpt04.utils;

import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.model.dto.CardDto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CardObjects {

    public static final String CVV_VALUE = "cvv";
    public static final String EXPIRES_VALUE = "2022";
    public static final String CARD_NUMBER_VALUE = "12345";

    private CardObjects() {

    }

    public static List<CardEntity> getDummyCards(int size) {
        List<CardEntity> cardEntities = new ArrayList<>(size);

        for (int i = 0; i < size; i++) {
            CardEntity cardEntity = CardEntity.builder()
                    .id(UUID.randomUUID())
                    .cvv(CVV_VALUE)
                    .expires(EXPIRES_VALUE)
                    .number(CARD_NUMBER_VALUE + i)
                    .build();
            UserDetailsEntity userDetailsEntity = UserDetailsObjects.getDummyUserEntity("name" + i,
                    "password" + i, "1234567" + i, "first" + i, "last" + i,
                    cardEntity);
            cardEntity.setUser(userDetailsEntity);
            cardEntities.add(cardEntity);
        }

        return cardEntities;
    }

    public static CardDto getCardDto() {
        return CardDto.builder()
                .id(UUID.randomUUID().toString())
                .ccv(CVV_VALUE)
                .expires(EXPIRES_VALUE)
                .cardNumber(CARD_NUMBER_VALUE)
                .build();
    }

    public static CardDto getCardDto(String cardId) {
        CardDto cardDto = getCardDto();
        cardDto.setId(cardId);
        return cardDto;
    }

    public static CardDto getCardDtoWithoutId() {
        return getCardDto(null);
    }

    public static CardDto getAddCardDto() {
        CardDto cardDto = getCardDto();
        cardDto.setUserId(UUID.randomUUID().toString());
        return cardDto;
    }

    public static CardEntity getCardEntity(String cardId, String userId) {
        return CardEntity.toEntity(getCardDto(cardId), UserDetailsObjects.getJoeDoeEntity(userId));
    }

    public static CardEntity getCardEntity(String userId) {
        return CardEntity.toEntity(getCardDtoWithoutId(), UserDetailsObjects.getJoeDoeEntity(userId));
    }

    public static CardDto getCardDtoWithCustomerId(String customerId) {
        return CardDto.builder()
                .id(UUID.randomUUID().toString())
                .ccv(CVV_VALUE)
                .expires(EXPIRES_VALUE)
                .cardNumber(CARD_NUMBER_VALUE)
                .userId(customerId)
                .build();
    }
}
