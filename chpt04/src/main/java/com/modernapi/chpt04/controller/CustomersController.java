package com.modernapi.chpt04.controller;

import com.modernapi.chpt04.controller.handler.ResourceNotCreatedException;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.service.UserService;
import com.modernapi.model.dto.AddressDto;
import com.modernapi.model.dto.CardDto;
import com.modernapi.model.dto.UserDto;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Validated
@RestController
@RequestMapping("customers")
public class CustomersController {
    private final UserService userService;

    @Autowired
    public CustomersController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    ResponseEntity<Iterable<UserDto>> getAllCustomers() {
        log.info("Retrieving all users");
        return ResponseEntity.ok(StreamSupport.stream(userService.getAll().spliterator(), false)
                .map(UserDetailsEntity::toDto)
                .collect(Collectors.toList()));
    }

    @PostMapping
    ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto) {
        log.info("Creating user {}", userDto);
        return userService.createUser(userDto).map(UserDetailsEntity::toDto).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotCreatedException(userDto));
    }

    @GetMapping("{id}")
    ResponseEntity<UserDto> getUserById(@PathVariable("id") @ValidUUID("User") String id) {
        log.info("Retrieving user by id: {}", id);
        return userService.getById(id).map(UserDetailsEntity::toDto)
                .map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException(ResourceType.USER, id));
    }

    @DeleteMapping("{id}")
    ResponseEntity<Object> removeUserById(@PathVariable("id") @ValidUUID("User") String id) {
        log.info("Removing user identified by {}", id);
        userService.deleteById(id);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("{id}/cards")
    ResponseEntity<CardDto> getCardByUserId(@PathVariable("id") @ValidUUID("User") String id) {
        log.info("Retrieving cards for user identified by: {}", id);
        return ResponseEntity.ok(userService.getCardById(id).map(CardEntity::toDto)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.USER, id)));
    }

    @GetMapping("{id}/addresses")
    ResponseEntity<Iterable<AddressDto>> getAddressesByUserId(@PathVariable("id") @ValidUUID("User") String id) {
        log.info("Retrieving addresses for user identified by: {}", id);
        return ResponseEntity.ok(userService.getAddressesById(id)
                .map(address -> StreamSupport.stream(address.spliterator(), false)
                        .map(AddressEntity::toDto)
                        .collect(Collectors.toList()))
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.USER, id)));
    }
}
