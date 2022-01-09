package com.modernapi.chpt04.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.service.AddressService;
import com.modernapi.model.dto.AddAddressDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AddressesController.class})
class AddressesControllerTest {
    private final static String ROOT_URL = "/addresses";
    private final static String BY_ID_URL = ROOT_URL + "/{id}";
    @MockBean
    private AddressService service;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void cleanUp() {
        reset(service);
    }

    @Test
    void getAllAddresses_noAddressAvailable_returnAnEmptyList() throws Exception {
        //given
        String expectedPayload = "[]";

        //when
        ResultActions result = mockMvc.perform(get(ROOT_URL).accept(MediaType.APPLICATION_JSON)).andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedPayload));
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 10, 15})
    void getAllAddresses_addressAreAvailable_returnACompleteList(int size) throws Exception {
        //given
        Iterable<AddressEntity> dummyAddresses = createDummyAddresses(size);
        when(service.getAllAddresses()).thenReturn(dummyAddresses);
        String expectedPayload = objectMapper.writeValueAsString(StreamSupport.stream(dummyAddresses.spliterator(), false)
                .map(AddressEntity::toDto).collect(Collectors.toList()));

        //when
        ResultActions result = mockMvc.perform(get(ROOT_URL).accept(MediaType.APPLICATION_JSON)).andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedPayload));
    }

    @Test
    void createAddress_addressWasPersisted_returnPopulatedInstance() throws Exception {
        //given
        String id = UUID.randomUUID().toString();
        AddAddressDto addressDto = getDummyAddAddressDto();
        when(service.createAddress(eq((addressDto)))).thenAnswer(answer -> {
            AddAddressDto argument = answer.getArgument(0, AddAddressDto.class);
            argument.setId(id);
            return AddressEntity.dtoToEntity(argument);
        });

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL).content(objectMapper.writeValueAsString(addressDto)).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void createAddress_addressWasNotPersisted_throwException() throws Exception {
        //given
        AddAddressDto addressDto = getDummyAddAddressDto();
        when(service.createAddress(eq((addressDto)))).thenReturn(Optional.empty());
        ErrorCodes expectedErrorCode = ErrorCodes.RESOURCE_NOT_CREATED;

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL).content(objectMapper.writeValueAsString(addressDto)).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorCode").value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath("$.message").value(expectedErrorCode.getErrorMessage()))
                .andExpect(jsonPath("$.url").value("http://localhost/addresses"))
                .andExpect(jsonPath("$.reqMethod").value("POST"));
    }

    @Test
    void getAddressById_addressExists_instanceIsReturned() throws Exception {
        //given
        AddressEntity addressEntity = getDummyAddressDto();
        String id = addressEntity.getId().toString();
        when(service.getAddressesById(eq(id))).thenReturn(Optional.of(addressEntity));

        //when
        ResultActions result = mockMvc.perform(get(BY_ID_URL, id)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(addressEntity.toDto())));
    }

    @Test
    void getAddressById_addressDoesNotExist_404IsReturned() throws Exception {
        //given
        when(service.getAddressesById(anyString())).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(get(BY_ID_URL, UUID.randomUUID().toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isNotFound());
    }


    @Test
    void deleteAddressById_addressDoesNotExist_return202() throws Exception {
        //given
        String id = UUID.randomUUID().toString();

        //when
        ResultActions result = mockMvc.perform(delete(BY_ID_URL, id)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isAccepted());
        verify(service).deleteAddressById(eq(id));
    }

    @Test
    void deleteAddressById_addressExists_return202() throws Exception {
        //given
        String id = UUID.randomUUID().toString();

        //when
        ResultActions result = mockMvc.perform(delete(BY_ID_URL, id)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isAccepted());
        verify(service).deleteAddressById(eq(id));
    }

    private AddAddressDto getDummyAddAddressDto() {
        return AddAddressDto.addAddressReqBuilder()
                .city("city")
                .country("country")
                .number("number")
                .pinCode("pincode")
                .residency("residency")
                .userId("some-user-id")
                .build();
    }

    private AddressEntity getDummyAddressDto() {
        return AddressEntity.builder()
                .id(UUID.randomUUID())
                .city("city")
                .country("country")
                .number("number")
                .pinCode("pincode")
                .residency("residency")
                .build();
    }

    Iterable<AddressEntity> createDummyAddresses(int size) {
        List<AddressEntity> addressEntities = new ArrayList<>(size);

        for (int i = 0; i < size; i++) {
            addressEntities.add(AddressEntity.builder()
                    .id(UUID.randomUUID())
                    .city("city_" + i)
                    .country("country_" + i)
                    .number("1" + i)
                    .street("street_" + i)
                    .pinCode("pincode_" + i)
                    .state("state_" + i)
                    .residency("residency_" + i)
                    .build());
        }

        return addressEntities;
    }

}