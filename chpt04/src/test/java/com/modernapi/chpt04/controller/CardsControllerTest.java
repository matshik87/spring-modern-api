package com.modernapi.chpt04.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.service.CardService;
import com.modernapi.chpt04.utils.CardObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import com.modernapi.model.dto.CardDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.modernapi.chpt04.controller.handler.ErrorCodes.BAD_REQUEST;
import static com.modernapi.chpt04.controller.handler.ErrorCodes.RESOURCE_NOT_CREATED;
import static com.modernapi.chpt04.utils.TestResources.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {CardsController.class})
class CardsControllerTest {
    private final static String ROOT_URL = "/cards";
    private final static String BY_ID_URL = ROOT_URL + "/{id}";

    @MockBean
    private CardService cardService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllCards_noCards_emptyListIsReturned() throws Exception {
        //given
        when(cardService.retrieveAll()).thenReturn(List.of());

        //when
        ResultActions result = mockMvc.perform(get(ROOT_URL).accept(APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getAllCards_cardsExist_allCardsAreReturned() throws Exception {
        //given
        List<CardEntity> dummyCards = CardObjects.getDummyCards(5);
        when(cardService.retrieveAll()).thenReturn(dummyCards);
        String expectedPayload = objectMapper.writeValueAsString(dummyCards.stream().map(CardEntity::toDto).collect(Collectors.toList()));

        //when
        ResultActions result = mockMvc.perform(get(ROOT_URL).accept(APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().json(expectedPayload));
    }

    @Test
    void createCard_validPayloadReceived_cardWasCreated() throws Exception {
        //given
        CardDto validPayload = CardObjects.getAddCardDto();
        UserDetailsEntity userDetailsEntity = UserDetailsObjects.getJoeDoeEntity(validPayload.getUserId());
        CardEntity cardEntity = CardEntity.toEntity(validPayload, userDetailsEntity);

        when(cardService.register(validPayload)).thenReturn(Optional.of(cardEntity));

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPayload)))
                .andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(cardEntity.toDto())));
    }

    @Test
    void createCard_validPayloadReceivedButCouldNotCreateEntity_cardWasCreated() throws Exception {
        //given
        HttpStatus expectedResponseStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        ErrorCodes expectedError = RESOURCE_NOT_CREATED;
        CardDto validPayload = CardObjects.getAddCardDto();
        when(cardService.register(validPayload)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPayload)))
                .andDo(print());

        //then
        result.andExpect(status().isInternalServerError())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedResponseStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedError.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/cards"))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("POST"));
    }

    @Test
    void createCard_invalidPayloadReceived_400IsReturned() throws Exception {
        //given
        HttpStatus expectedResponseStatus = HttpStatus.BAD_REQUEST;
        ErrorCodes expectedError = BAD_REQUEST;
        CardDto invalidPayload = CardObjects.getCardDto();

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidPayload)))
                .andDo(print());

        //then
        verify(cardService, never()).register(invalidPayload);
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedResponseStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedError.getErrorMessage() +
                        " Details: ['user' identifier must be provided]"))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/cards"))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("POST"));
    }

    @Test
    void getCardByCardId_cardExistsForId_cardDtoIsReturned() throws Exception {
        //given
        String cardId = UUID.randomUUID().toString();
        CardDto validPayload = CardObjects.getCardDto(cardId);
        CardEntity cardEntity = CardEntity.toEntity(validPayload);
        when(cardService.retrieveById(cardId)).thenReturn(Optional.of(cardEntity));

        //when
        ResultActions result = mockMvc.perform(get(BY_ID_URL, cardId)
                        .contentType(APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ID_PATH).value(cardId));
    }

    @Test
    void getCardByCardId_cardDoesNotExistForId_cardDtoIsReturned() throws Exception {
        //given
        String cardId = UUID.randomUUID().toString();
        ErrorCodes expectedError = ErrorCodes.RESOURCE_NOT_FOUND;
        HttpStatus expectedStatus = HttpStatus.NOT_FOUND;
        when(cardService.retrieveById(cardId)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(get(BY_ID_URL, cardId)
                        .contentType(APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isNotFound())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedError.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/cards/" + cardId))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    @Test
    void getCardByCardId_invalidCardId_400IsReturned() throws Exception {
        //given
        String cardId = "i-am-so-invalid";
        ErrorCodes expectedError = BAD_REQUEST;
        HttpStatus expectedStatus = HttpStatus.BAD_REQUEST;
        when(cardService.retrieveById(cardId)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(get(BY_ID_URL, cardId)
                        .contentType(APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedError.getErrorMessage() +
                        " Details: [Identifier is not valid UUID resource for 'cardId']"))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/cards/" + cardId))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    @Test
    void removeCardById_validCardId_acceptedIsReturned() throws Exception {
        //given
        String cardId = UUID.randomUUID().toString();

        //when
        ResultActions result = mockMvc.perform(delete(BY_ID_URL, cardId)
                        .contentType(APPLICATION_JSON))
                .andDo(print());

        //then
        verify(cardService).deleteById(cardId);
        result.andExpect(status().isAccepted());
    }

    @Test
    void removeCardById_invalidCardId_400IsReturned() throws Exception {
        //given
        String cardId = "i-am-so-invalid";
        ErrorCodes expectedError = BAD_REQUEST;
        HttpStatus expectedStatus = HttpStatus.BAD_REQUEST;
        when(cardService.retrieveById(cardId)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(delete(BY_ID_URL, cardId)
                        .contentType(APPLICATION_JSON))
                .andDo(print());

        //then
        verify(cardService, never()).deleteById(cardId);
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedError.getErrorMessage() +
                        " Details: [Identifier is not valid UUID resource for 'cardId']"))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost/cards/" + cardId))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("DELETE"));
    }
}