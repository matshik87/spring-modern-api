package com.modernapi.chpt04.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.Application;
import com.modernapi.chpt04.config.AbstractDBConfig;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.repository.AddressRepository;
import com.modernapi.chpt04.utils.AddressObjects;
import com.modernapi.model.dto.AddressDto;
import org.assertj.core.api.Condition;
import org.assertj.core.api.ObjectAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static com.modernapi.chpt04.utils.AddressObjects.addAddressDto;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = {Application.class, AddressesController.class},
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = {AbstractDBConfig.DBInitialization.class})
class AddressesControllerIT extends AbstractDBConfig {
    private final static String ROOT_URL = "/addresses";
    private final static String BY_ID_URL = ROOT_URL + "/{id}";
    @Autowired
    private AddressRepository repository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AddressesController controller;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void getAllAddresses_noAddressAvailable_returnAnEmptyList() {
        //given
        List<AddressEntity> expectedPayload = List.of();

        //when
        ResponseEntity<List<AddressDto>> response = controller.getAllAddresses();

        //then
        assertListStatusCode(response, HttpStatus.OK, "GET Should return %s")
                .extracting(ResponseEntity::getBody)
                .isEqualTo(expectedPayload);
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 10, 15})
    void getAllAddresses_addressAreAvailable_returnACompleteList(int size) {
        //given
        List<AddressDto> expectedPayload = StreamSupport.stream(createDummyAddresses(size).spliterator(), false)
                .map(AddressEntity::toDto).collect(Collectors.toList());

        //when
        ResponseEntity<List<AddressDto>> response = controller.getAllAddresses();

        //then
        assertListStatusCode(response, HttpStatus.OK, "GET Should return %s")
                .extracting(ResponseEntity::getBody)
                .satisfies(new Condition<>(expectedPayload::containsAll, "Returned items are different"));
    }

    @Test
    void createAddress_addressWasPersisted_returnPopulatedInstance() {
        //given
        AddressDto addressDto = addAddressDto();

        //when
        ResponseEntity<AddressDto> result = controller.createAddress(addressDto);

        //then
        AddressDto expectedPayload = repository.findAll().iterator().next().toDto();
        assertObjectStatusCode(result, HttpStatus.OK, "POST Should return %s")
                .extracting(ResponseEntity::getBody)
                .isEqualTo(expectedPayload);
    }

    @Test
    void createAddress_requestCouldNotBeTransformedToEntity_returnsErrorResponse() {
        //given
        AddressDto addressDto = addAddressDto();
        addressDto.setId("soincorrect");
        HttpStatus expectedStatusCode = HttpStatus.BAD_REQUEST;
        ErrorCodes expectedErrorCode = ErrorCodes.BAD_REQUEST;

        //when
        //then
        assertThatThrownBy(() -> controller.createAddress(addressDto)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage(String.format("Invalid UUID string: %s", addressDto.getId()));

    }

    @Test
    void getAddressById_addressExists_instanceIsReturned() {
        //given
        String addressId = obtainDummyAddressId().toString();

        //when
        ResponseEntity<AddressDto> response = controller.getAddressById(addressId);

        //then
        assertObjectStatusCode(response, HttpStatus.OK, "GET by Id Should return %s status code")
                .extracting(ResponseEntity::getBody)
                .satisfies(new Condition<>(add -> add.getId().equals(addressId),
                        "Payload should contain instance with id: %s", addressId));
    }

    @Test
    void getAddressById_addressDoesNotExist_404IsReturned() {
        //given
        String addressId = UUID.randomUUID().toString();
        Exception expectedException = new ResourceNotFoundException(ResourceType.ADDRESS, addressId);
        //when

        //then
        assertThatThrownBy(() -> controller.getAddressById(addressId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(expectedException.getMessage());
    }


    @Test
    void deleteAddressById_addressDoesNotExist_return202() {
        //given
        String addressId = UUID.randomUUID().toString();

        //when
        ResponseEntity<?> response = controller.deleteAddressById(addressId);

        //then
        assertThat(response).satisfies(new Condition<>(resp -> resp.getStatusCode() == HttpStatus.ACCEPTED,
                "Delete should return 202"));
    }

    @Test
    void deleteAddressById_addressExists_return202() {
        //given
        String addressId = obtainDummyAddressId().toString();

        //when
        ResponseEntity<?> response = controller.deleteAddressById(addressId);

        //then
        assertThat(response).satisfies(new Condition<>(resp -> resp.getStatusCode() == HttpStatus.ACCEPTED,
                "Delete should return 202"));
    }

    UUID obtainDummyAddressId() {
        return repository.save(AddressObjects.addressEntity()).getId();
    }

    Iterable<AddressEntity> createDummyAddresses(int size) {
        return repository.saveAll(AddressObjects.addressEntities(size));
    }

    private ObjectAssert<ResponseEntity<List<AddressDto>>> assertListStatusCode(ResponseEntity<List<AddressDto>> response, HttpStatus statusCode, String message) {
        return assertThat(response).satisfies(new Condition<>(resp ->
                resp.getStatusCode() == statusCode, message, statusCode));
    }

    private ObjectAssert<ResponseEntity<AddressDto>> assertObjectStatusCode(ResponseEntity<AddressDto> response, HttpStatus statusCode, String errorMessage) {
        return assertThat(response).satisfies(new Condition<>(resp ->
                resp.getStatusCode() == statusCode, errorMessage, statusCode));
    }
}