package com.modernapi.chpt04.utils;

import com.modernapi.model.dto.ItemDto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ItemObjects {
    public static final double UNIT_PRICE = 2.0d;
    public static final int DEFAULT_AMOUNT = 1;

    private ItemObjects() {

    }

    public static ItemDto getDummyItemDto() {
        return ItemDto.builder()
                .id(UUID.randomUUID().toString())
                .unitPrice(UNIT_PRICE)
                .quantity(DEFAULT_AMOUNT)
                .build();
    }

    public static List<ItemDto> getItemDtoList(int size) {
        List<ItemDto> items = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            items.add(getDummyItemDto());
        }

        return items;
    }
}
