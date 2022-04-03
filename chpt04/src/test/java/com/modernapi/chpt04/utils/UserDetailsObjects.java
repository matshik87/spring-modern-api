package com.modernapi.chpt04.utils;

import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.model.dto.UserDto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class UserDetailsObjects {

    public static final String JOE_NAME = "Joe";
    public static final String JOE_LAST_NAME = "Doe";
    public static final String JOE_EMAIL = "joe.doe@domain.com";
    public static final String JOE_USERNAME = "joe_doe";
    public static final String PASSWORD_VALUE = "password";
    public static final String PHONE_VALUE = "1234567";
    public static final String STATUS_VALUE = "status";

    private UserDetailsObjects() {

    }

    public static UserDetailsEntity getDummyUserEntity(String username, String password, String phoneNumber,
                                                       String firstName, String lastName, CardEntity cardEntity) {
        return UserDetailsEntity.builder()
                .id(UUID.randomUUID())
                .firstName(firstName)
                .lastName(lastName)
                .card(cardEntity)
                .email(String.format("%s.%s@domain.com", firstName, lastName))
                .username(username)
                .password(password)
                .phone(phoneNumber)
                .status(STATUS_VALUE)
                .addresses(List.of())
                .build();
    }

    public static UserDto getUserDetailsDto(String userId, String username, String password, String phoneNumber,
                                            String firstName, String lastName, CardEntity cardEntity) {
        return UserDto.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(String.format("%s.%s@domain.com", firstName, lastName))
                .username(username)
                .password(password)
                .phone(phoneNumber)
                .build();
    }

    public static UserDetailsEntity getJoeDoeEntity() {
        return UserDetailsEntity.builder()
                .id(UUID.randomUUID())
                .firstName(JOE_NAME)
                .lastName(JOE_LAST_NAME)
                .email(JOE_EMAIL)
                .username(JOE_USERNAME)
                .password(PASSWORD_VALUE)
                .phone(PHONE_VALUE)
                .status(STATUS_VALUE)
                .addresses(StreamSupport.stream(
                                AddressObjects.addressEntities(2).spliterator(), false)
                        .collect(Collectors.toList()))
                .build();
    }

    public static UserDetailsEntity getJoeDoeEntityWithoutAddress() {
        return UserDetailsEntity.builder()
                .firstName(JOE_NAME)
                .lastName(JOE_LAST_NAME)
                .email(JOE_EMAIL)
                .username(JOE_USERNAME)
                .password(PASSWORD_VALUE)
                .phone(PHONE_VALUE)
                .status(STATUS_VALUE)
                .addresses(List.of())
                .build();
    }

    public static UserDetailsEntity getJoeDoeEntity(int idx) {
        return UserDetailsEntity.builder()
                .firstName(JOE_NAME + idx)
                .lastName(JOE_LAST_NAME + idx)
                .email(JOE_EMAIL)
                .username(JOE_USERNAME)
                .password(PASSWORD_VALUE)
                .phone(PHONE_VALUE)
                .status(STATUS_VALUE)
                .addresses(List.of())
                .build();
    }

    public static UserDetailsEntity getJoeDoeEntity(String userId) {
        UserDetailsEntity joeDoeEntity = getJoeDoeEntity();
        joeDoeEntity.setId(UUID.fromString(userId));
        return joeDoeEntity;
    }

    public static UserDto getAddJoeDoeDto() {
        return UserDto.builder()
                .firstName(JOE_NAME)
                .lastName(JOE_LAST_NAME)
                .email(JOE_EMAIL)
                .username(JOE_USERNAME)
                .password(PASSWORD_VALUE)
                .phone(PHONE_VALUE)
                .userStatus(STATUS_VALUE)
                .build();
    }

    public static List<UserDetailsEntity> getUserDetailsEntityList(int size) {
        List<UserDetailsEntity> resultList = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            UUID userId = UUID.randomUUID();
            UserDetailsEntity dummyUserEntity = getDummyUserEntity("user_" + i, "password_" + i,
                    "12345_" + i, "fist_" + i, "last_" + i,
                    CardObjects.getCardEntity(userId.toString()));
            dummyUserEntity.setId(userId);
            resultList.add(dummyUserEntity);
        }
        return resultList;
    }

    public static UserDto getJoeDoeDto() {
        return getJoeDoeEntity().toDto();
    }
}
