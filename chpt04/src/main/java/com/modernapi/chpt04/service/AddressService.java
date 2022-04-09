package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.model.dto.AddressDto;

import java.util.Optional;

public interface AddressService extends BaseService {
    Optional<AddressEntity> createAddress(AddressDto addressDto);

    void deleteAddressById(String id);

    Optional<AddressEntity> getAddressesById(String id);

    Iterable<AddressEntity> getAllAddresses();
}
