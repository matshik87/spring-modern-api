package com.modernapi.chpt04.controller;

import com.modernapi.chpt04.controller.handler.ResourceNotCreatedException;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Valid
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
                .map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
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
        return ResponseEntity.ok(userService.getCardById(id).map(CardEntity::toDto).get());
    }

    @GetMapping("{id}/addresses")
    ResponseEntity<Iterable<AddressDto>> getAddressesByUserId(@PathVariable("id") @ValidUUID("User") String id) {
        log.info("Retrieving addresses for user identified by: {}", id);
        return ResponseEntity.ok(userService.getAddressesById(id)
                .map(cards -> StreamSupport.stream(cards.spliterator(), false)
                        .map(AddressEntity::toDto)
                        .collect(Collectors.toList()))
                .orElseGet(List::of));
    }
}
