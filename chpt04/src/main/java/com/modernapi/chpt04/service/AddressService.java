package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.model.dto.AddAddressDto;

import java.util.Optional;

public interface AddressService {
    Optional<AddressEntity> createAddress(AddAddressDto addAddressDto);

    void deleteAddressById(String id);

    Optional<AddressEntity> getAddressesById(String id);

    Iterable<AddressEntity> getAllAddresses();
}
