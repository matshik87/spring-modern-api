package com.modernapi.chpt04.utils;

import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.model.dto.OrderDto;

import java.util.UUID;

public class OrderObjects {
    private OrderObjects() {

    }

    public static OrderDto getNewOrderDto(String customerId) {
        return getOrderDto(null, customerId, 1);
    }

    public static OrderDto getOrderDto(String orderId, String customerId, int itemsAmount) {
        return OrderDto.builder()
                .id(orderId)
                .customerId(customerId)
                .card(CardObjects.getCardDtoWithCustomerId(customerId))
                .address(AddressObjects.addressDto(customerId))
                .items(ItemObjects.getItemDtoList(itemsAmount))
                .build();
    }

    public static OrderEntity getOrderEntity(String customerId) {
        return OrderEntity.builder()
                .id(UUID.randomUUID())
                .customer(UserDetailsObjects.getJoeDoeEntity(customerId))
                .card(CardObjects.getCardEntity(customerId))
                .address(AddressObjects.addressEntity())
                .build();
    }

    public static OrderEntity getOrderEntity(String cardId, String customerId) {
        return OrderEntity.builder()
                .id(UUID.randomUUID())
                .customer(UserDetailsObjects.getJoeDoeEntity(customerId))
                .card(CardObjects.getCardEntity(cardId, customerId))
                .address(AddressObjects.addressEntity())
                .build();
    }
}
