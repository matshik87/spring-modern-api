package com.modernapi.chpt04.controller;

import com.modernapi.chpt04.controller.handler.ResourceNotCreatedException;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.service.AddressService;
import com.modernapi.model.dto.AddressDto;
import com.modernapi.model.dto.groups.CreationCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.springframework.http.ResponseEntity.ok;

@Slf4j
@RestController
@RequestMapping("addresses")
@Validated
public class AddressesController {
    private final AddressService addressService;

    @Autowired
    public AddressesController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    ResponseEntity<List<AddressDto>> getAllAddresses() {
        log.info("Retrieving all addresses");
        return ok(StreamSupport.stream(addressService.getAllAddresses().spliterator(), false)
                .map(AddressEntity::toDto).collect(Collectors.toList()));
    }

    @PostMapping
    ResponseEntity<AddressDto> createAddress(@RequestBody @Validated({CreationCheck.class}) AddressDto newAddress) {
        log.info("Creating new Address: {}", newAddress);
        Optional<AddressEntity> addressOption = addressService.createAddress(newAddress);
        AddressEntity addressEntity = addressOption.orElseThrow(() -> new ResourceNotCreatedException(newAddress));
        log.info("New Address created: {}", addressEntity);
        return ok(addressEntity.toDto());
    }

    @GetMapping("{id}")
    ResponseEntity<AddressDto> getAddressById(@PathVariable @ValidUUID("Address") String id) {
        log.info("Retrieving address by id: {}", id);
        return addressService.getAddressesById(id).map(address -> ok(address.toDto()))
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.ADDRESS, id));
    }

    @DeleteMapping("{id}")
    ResponseEntity<?> deleteAddressById(@PathVariable @ValidUUID("Address") String id) {
        log.info("Removing address by id: {}", id);
        addressService.deleteAddressById(id);
        return ResponseEntity.accepted().build();
    }
}
