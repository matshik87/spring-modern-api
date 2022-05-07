package com.modernapi.chpt04.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.service.UserService;
import com.modernapi.chpt04.utils.AddressObjects;
import com.modernapi.chpt04.utils.CardObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import com.modernapi.model.dto.AddressDto;
import com.modernapi.model.dto.UserDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static com.modernapi.chpt04.utils.TestResources.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {CustomersController.class})
class CustomersControllerTest {
    private static final String ROOT_URL = "/customers";
    private static final String ROOT_WITH_ID_URL = ROOT_URL + "/{id}";
    private static final String CARDS_URL = ROOT_WITH_ID_URL + "/cards";
    private static final String ADDRESSES_URL = ROOT_WITH_ID_URL + "/addresses";

    @MockBean
    private UserService userService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllCustomers_noCustomers_emptyListIsReturned() throws Exception {
        //given
        String expectedPayload = "[]";
        when(userService.getAll()).thenReturn(List.of());

        //when
        ResultActions resultActions = mockMvc.perform(get(ROOT_URL)).andDo(print());

        //then
        resultActions.andExpect(status().isOk())
                .andExpect(content().json(expectedPayload));
    }

    @ParameterizedTest
    @ValueSource(ints = {8, 16, 32})
    void getAllCustomers_anyCustomers_allCustomersAreReturned(int size) throws Exception {
        //given
        List<UserDetailsEntity> list = UserDetailsObjects.getUserDetailsEntityList(size);
        when(userService.getAll()).thenReturn(list);
        String expectedPayload = objectMapper.writeValueAsString(list.stream().map(UserDetailsEntity::toDto)
                .collect(Collectors.toList()));

        //when
        ResultActions resultActions = mockMvc.perform(get(ROOT_URL)).andDo(print());

        //then
        resultActions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedPayload));
    }

    @Test
    void createUser_validPayload_newUserDtoIsReturned() throws Exception {
        //given
        UserDto validPayload = UserDetailsObjects.getAddJoeDoeDto();
        String expectedId = UUID.randomUUID().toString();
        when(userService.createUser(validPayload)).thenAnswer(answer -> {
            UserDto argument = answer.getArgument(0, UserDto.class);
            argument.setId(expectedId);
            return Optional.of(UserDetailsEntity.toEntity(argument));
        });

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validPayload)));

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ID_PATH).value(expectedId));
    }

    @Test
    void createUser_cannotCreateUser_errorIsReturned() throws Exception {
        //given
        UserDto validPayload = UserDetailsObjects.getAddJoeDoeDto();
        ErrorCodes expectedErrorCode = ErrorCodes.RESOURCE_NOT_CREATED;
        HttpStatus expectedStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        when(userService.createUser(validPayload)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validPayload)));

        //then
        result.andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedErrorCode.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/customers"))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("POST"));
    }

    @Test
    void getUserById_customerExists_dtoIsReturned() throws Exception {
        //given
        UserDetailsEntity response = UserDetailsObjects.getJoeDoeEntity();
        String userId = response.getId().toString();
        when(userService.getById(userId)).thenReturn(Optional.of(response));
        String expectedResponse = objectMapper.writeValueAsString(response.toDto());

        //when
        ResultActions result = mockMvc.perform(get(ROOT_WITH_ID_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedResponse));
    }

    @Test
    void getUserById_customerDoesNotExist_errorIsReturned() throws Exception {
        //given
        String userId = UUID.randomUUID().toString();
        when(userService.getById(userId)).thenReturn(Optional.empty());
        ErrorCodes expectedErrorCode = ErrorCodes.RESOURCE_NOT_FOUND;
        HttpStatus expectedStatus = HttpStatus.NOT_FOUND;

        //when
        ResultActions result = mockMvc.perform(get(ROOT_WITH_ID_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        result.andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedErrorCode.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/customers/" + userId))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    @Test
    void getUserById_invalidId_errorIsReturned() throws Exception {
        //given
        String userId = "i-am-so-invalid";
        ErrorCodes expectedErrorCode = ErrorCodes.BAD_REQUEST;
        HttpStatus expectedStatus = HttpStatus.BAD_REQUEST;
        String expectedMessage = expectedErrorCode.getErrorMessage() + " Details: [Identifier is not valid UUID resource for 'User']";

        //when
        ResultActions result = mockMvc.perform(get(ROOT_WITH_ID_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        verify(userService, never()).getById(anyString());
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedMessage))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/customers/" + userId))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    @Test
    void removeUserById_validId_acceptIsReturned() throws Exception {
        //given
        String userId = UUID.randomUUID().toString();

        //when
        ResultActions result = mockMvc.perform(delete(ROOT_WITH_ID_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        verify(userService).deleteById(userId);
        result.andExpect(status().isAccepted());
    }

    @Test
    void removeUserById_invalidId_errorIsReturned() throws Exception {
        //given
        String userId = "i-am-so-invalid";
        ErrorCodes expectedErrorCode = ErrorCodes.BAD_REQUEST;
        HttpStatus expectedStatus = HttpStatus.BAD_REQUEST;
        String expectedMessage = expectedErrorCode.getErrorMessage() + " Details: [Identifier is not valid UUID resource for 'User']";

        //when
        ResultActions result = mockMvc.perform(delete(ROOT_WITH_ID_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        verify(userService, never()).deleteById(userId);
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedMessage))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/customers/" + userId))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("DELETE"));
    }

    @Test
    void getCardByUserId_userExists_usersCardDtoIsReturned() throws Exception {
        //given
        String userId = UUID.randomUUID().toString();
        CardEntity cardEntity = CardObjects.getCardEntity(UUID.randomUUID().toString(), userId);
        String expectedPayload = objectMapper.writeValueAsString(cardEntity.toDto());
        when(userService.getCardById(userId)).thenReturn(Optional.of(cardEntity));

        //when
        ResultActions result = mockMvc.perform(get(CARDS_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedPayload));
    }

    @Test
    void getCardByUserId_userDoesNotExist_errorIsReturned() throws Exception {
        //given
        String userId = UUID.randomUUID().toString();
        ErrorCodes expectedErrorCode = ErrorCodes.RESOURCE_NOT_FOUND;
        HttpStatus expectedStatus = HttpStatus.NOT_FOUND;
        when(userService.getCardById(userId)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(get(CARDS_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        result.andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedErrorCode.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/customers/" + userId + "/cards"))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    @Test
    void getCardByUserId_invalidId_errorIsReturned() throws Exception {
        //given
        String userId = "i-am-so-invalid";
        ErrorCodes expectedErrorCode = ErrorCodes.BAD_REQUEST;
        HttpStatus expectedStatus = HttpStatus.BAD_REQUEST;
        String expectedMessage = expectedErrorCode.getErrorMessage() + " Details: [Identifier is not valid UUID resource for 'User']";

        //when
        ResultActions result = mockMvc.perform(get(CARDS_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        verify(userService, never()).getCardById(userId);
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedMessage))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/customers/" + userId + "/cards"))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    @ParameterizedTest
    @ValueSource(ints = {8, 16, 32})
    void getAddressesByUserId_userExists_usersCardDtoIsReturned(int size) throws Exception {
        //given
        String userId = UUID.randomUUID().toString();
        Iterable<AddressEntity> addressEntities = AddressObjects.addressEntities(size);
        List<AddressDto> addressDtoList = StreamSupport.stream(addressEntities.spliterator(), false)
                .map(AddressEntity::toDto).collect(Collectors.toList());
        String expectedPayload = objectMapper.writeValueAsString(addressDtoList);
        when(userService.getAddressesById(userId)).thenReturn(Optional.of(addressEntities));

        //when
        ResultActions result = mockMvc.perform(get(ADDRESSES_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedPayload));
    }

    @Test
    void getAddressesByUserId_userDoesNotExist_errorIsReturned() throws Exception {
        //given
        String userId = UUID.randomUUID().toString();
        ErrorCodes expectedErrorCode = ErrorCodes.RESOURCE_NOT_FOUND;
        HttpStatus expectedStatus = HttpStatus.NOT_FOUND;
        when(userService.getAddressesById(userId)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(get(ADDRESSES_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        result.andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedErrorCode.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/customers/" + userId + "/addresses"))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    @Test
    void getAddressesByUserId_invalidId_errorIsReturned() throws Exception {
        //given
        String userId = "i-am-so-invalid";
        ErrorCodes expectedErrorCode = ErrorCodes.BAD_REQUEST;
        HttpStatus expectedStatus = HttpStatus.BAD_REQUEST;
        String expectedMessage = expectedErrorCode.getErrorMessage() + " Details: [Identifier is not valid UUID resource for 'User']";

        //when
        ResultActions result = mockMvc.perform(get(ADDRESSES_URL, userId).accept(MediaType.APPLICATION_JSON));

        //then
        verify(userService, never()).getAddressesById(userId);
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedErrorCode.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedMessage))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/customers/" + userId + "/addresses"))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }
}