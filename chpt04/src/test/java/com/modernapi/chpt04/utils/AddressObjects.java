package com.modernapi.chpt04.utils;

import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.model.dto.AddressDto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AddressObjects {

    public static final String CITY_VALUE = "city";
    public static final String COUNTRY_VALUE = "country";
    public static final String NUMBER_VALUE = "number";
    public static final String PINCODE_VALUE = "pincode";
    public static final String RESIDENCY_VALUE = "residency";
    public static final String USER_ID_VALUE = UUID.randomUUID().toString();
    public static final String STATE_VALUE = "state";
    public static final String STREET_VALUE = "street";

    private AddressObjects() {

    }

    public static AddressDto addAddressDto() {
        return AddressDto.builder()
                .country(COUNTRY_VALUE)
                .state(STATE_VALUE)
                .street(STREET_VALUE)
                .residency(RESIDENCY_VALUE)
                .city(CITY_VALUE)
                .number(NUMBER_VALUE)
                .pinCode(PINCODE_VALUE)
                .userId(USER_ID_VALUE)
                .build();
    }

    public static AddressDto addressDto() {
        return AddressDto.builder()
                .id(UUID.randomUUID().toString())
                .country(COUNTRY_VALUE)
                .state(STATE_VALUE)
                .street(STREET_VALUE)
                .residency(RESIDENCY_VALUE)
                .city(CITY_VALUE)
                .number(NUMBER_VALUE)
                .pinCode(PINCODE_VALUE)
                .build();
    }

    public static AddressDto addressDto(String userId) {
        return AddressDto.builder()
                .id(UUID.randomUUID().toString())
                .country(COUNTRY_VALUE)
                .state(STATE_VALUE)
                .street(STREET_VALUE)
                .residency(RESIDENCY_VALUE)
                .city(CITY_VALUE)
                .number(NUMBER_VALUE)
                .pinCode(PINCODE_VALUE)
                .userId(userId)
                .build();
    }

    public static AddressEntity addressEntity() {
        return AddressEntity.builder()
                .id(UUID.randomUUID())
                .city(CITY_VALUE)
                .state(STATE_VALUE)
                .street(STREET_VALUE)
                .country(COUNTRY_VALUE)
                .number(NUMBER_VALUE)
                .pinCode(PINCODE_VALUE)
                .residency(RESIDENCY_VALUE)
                .build();
    }

    public static AddressEntity addressEntity(String addressId) {
        return AddressEntity.builder()
                .id(UUID.fromString(addressId))
                .city(CITY_VALUE)
                .state(STATE_VALUE)
                .street(STREET_VALUE)
                .country(COUNTRY_VALUE)
                .number(NUMBER_VALUE)
                .pinCode(PINCODE_VALUE)
                .residency(RESIDENCY_VALUE)
                .build();
    }

    public static Iterable<AddressEntity> addressEntities(int size) {
        List<AddressEntity> addressEntities = new ArrayList<>(size);

        for (int i = 0; i < size; i++) {
            addressEntities.add(AddressEntity.builder()
                    .id(UUID.randomUUID())
                    .city("city_" + i)
                    .country("country_" + i)
                    .number("1" + i)
                    .street("street_" + i)
                    .pinCode("pincode_" + i)
                    .state("state_" + i)
                    .residency("residency_" + i)
                    .build());
        }

        return addressEntities;
    }
}
