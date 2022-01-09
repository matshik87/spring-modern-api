package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.repository.AddressRepository;
import com.modernapi.model.dto.AddAddressDto;
import com.modernapi.model.dto.AddressDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class AddressServiceImpl implements AddressService {
    private final AddressRepository repository;

    @Autowired
    public AddressServiceImpl(AddressRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<AddressEntity> createAddress(AddAddressDto addAddressDto) {
        log.info("New Address: {}", addAddressDto);
        Optional<AddressEntity> addressOptional = AddressEntity.dtoToEntity(addAddressDto);
        log.debug("Saving new address.");
        return Optional.of(repository.save(addressOptional
                .orElseThrow(() -> new IllegalArgumentException("Address was not specified."))));
    }

    @Override
    public void deleteAddressById(String id) {
        UUID uuid = UUID.fromString(id);
        if (repository.existsById(uuid)) {
            log.info("Removing address identified by id: {}.", id);
            repository.deleteById(uuid);
        } else {
            log.info("Address does not exist.");
        }
    }

    @Override
    public Optional<AddressEntity> getAddressesById(String id) {
        log.info("Retrieving address by id: {}", id);
        return repository.findById(UUID.fromString(id));
    }

    @Override
    public Iterable<AddressEntity> getAllAddresses() {
        log.info("Retrieving all addresses");
        return repository.findAll();
    }
}
