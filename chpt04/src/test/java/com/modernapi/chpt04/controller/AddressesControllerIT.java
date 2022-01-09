package com.modernapi.chpt04.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.Application;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.repository.AddressRepository;
import com.modernapi.model.dto.AddAddressDto;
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

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = {Application.class, AddressesController.class}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
class AddressesControllerIT {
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
                .isEqualTo(expectedPayload);
    }

    @Test
    void createAddress_addressWasPersisted_returnPopulatedInstance() {
        //given
        AddAddressDto addressDto = getDummyAddAddressDto();

        //when
        ResponseEntity<AddressDto> result = controller.createAddress(addressDto);

        //then
        AddressDto expectedPayload = repository.findAll().iterator().next().toDto();
        assertObjectStatusCode(result, HttpStatus.OK, "POST Should return %s")
                .extracting(ResponseEntity::getBody)
                .isEqualTo(expectedPayload);
    }

    @Test
    void createAddress_requestCouldNotBeTransformedToEntity_returnsErrorResponse() throws Exception {
        //given
        AddAddressDto addressDto = getDummyAddAddressDto();
        addressDto.setId("soincorrect");
        HttpStatus expectedStatusCode = HttpStatus.BAD_REQUEST;
        ErrorCodes expectedErrorCode = ErrorCodes.BAD_REQUEST;

        //when
        //then
        assertThatThrownBy(() -> controller.createAddress(addressDto)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage(String.format("Invalid UUID string: %s", addressDto.getId()));

    }

    @Test
    void getAddressById_addressExists_instanceIsReturned() throws Exception {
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
    void getAddressById_addressDoesNotExist_404IsReturned() throws Exception {
        //given
        String addressId = UUID.randomUUID().toString();

        //when
        ResponseEntity<AddressDto> response = controller.getAddressById(addressId);

        //then
        assertObjectStatusCode(response, HttpStatus.NOT_FOUND, "GET by Id Should return %s status code")
                .extracting(ResponseEntity::getBody).isNull();
    }


    @Test
    void deleteAddressById_addressDoesNotExist_return202() throws Exception {
        //given
        String addressId = UUID.randomUUID().toString();

        //when
        ResponseEntity<?> response = controller.deleteAddressById(addressId);

        //then
        assertThat(response).satisfies(new Condition<>(resp -> resp.getStatusCode() == HttpStatus.ACCEPTED,
                "Delete should return 202"));
    }

    @Test
    void deleteAddressById_addressExists_return202() throws Exception {
        //given
        String addressId = obtainDummyAddressId().toString();

        //when
        ResponseEntity<?> response = controller.deleteAddressById(addressId);

        //then
        assertThat(response).satisfies(new Condition<>(resp -> resp.getStatusCode() == HttpStatus.ACCEPTED,
                "Delete should return 202"));
    }

    private AddAddressDto getDummyAddAddressDto() {
        return AddAddressDto.addAddressReqBuilder()
                .country("country")
                .state("state")
                .city("city")
                .street("street")
                .number("number")
                .pinCode("pincode")
                .residency("residency")
                .userId("some-user-id")
                .build();
    }

    UUID obtainDummyAddressId() {
        return repository.save(AddressEntity.builder()
                .city("city")
                .country("country")
                .number("1")
                .street("street")
                .pinCode("pincode")
                .state("state")
                .residency("residency")
                .build()).getId();
    }

    Iterable<AddressEntity> createDummyAddresses(int size) {
        List<AddressEntity> addressEntities = new ArrayList<>(size);

        for (int i = 0; i < size; i++) {
            addressEntities.add(AddressEntity.builder()
                    .city("city_" + i)
                    .country("country_" + i)
                    .number("1" + i)
                    .street("street_" + i)
                    .pinCode("pincode_" + i)
                    .state("state_" + i)
                    .residency("residency_" + i)
                    .build());
        }

        return repository.saveAll(addressEntities);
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