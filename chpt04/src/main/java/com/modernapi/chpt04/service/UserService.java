package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.model.dto.UserDto;

import java.util.Optional;

public interface UserService extends BaseService {
    void deleteById(String id);

    Optional<Iterable<AddressEntity>> getAddressesById(String id);

    Iterable<UserDetailsEntity> getAll();

    Optional<CardEntity> getCardById(String id);

    Optional<UserDetailsEntity> getById(String id);

    Optional<UserDetailsEntity> createUser(UserDto userDto);
}
