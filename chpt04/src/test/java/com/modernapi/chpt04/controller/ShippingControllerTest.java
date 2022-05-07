package com.modernapi.chpt04.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.entity.ShipmentEntity;
import com.modernapi.chpt04.service.ShipmentService;
import com.modernapi.chpt04.utils.ShipmentObjects;
import com.modernapi.model.dto.ShipmentDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Optional;
import java.util.UUID;

import static com.modernapi.chpt04.utils.TestResources.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {ShippingController.class})
class ShippingControllerTest {
    private final static String ROOT_URL = "/shipping";
    private final static String ROOT_ID_URL = ROOT_URL + "/{id}";

    @MockBean
    private ShipmentService shipmentService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shipOrder_onSuccessfulCreate_dtoIsReturned() throws Exception {
        //given
        ShipmentDto request = ShipmentObjects.getShipmentOrderDto();
        String id = UUID.randomUUID().toString();
        when(shipmentService.placeOrder(request)).thenAnswer(answer -> {
            ShipmentDto arg = answer.getArgument(0, ShipmentDto.class);
            arg.setOrderId(id);
            return Optional.of(ShipmentEntity.toEntity(arg));
        });

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ORDER_ID_PATH).value(id));
    }

    @Test
    void shipOrder_couldNotBeCreated_errorIsReturned() throws Exception {
        //given
        ShipmentDto request = ShipmentObjects.getShipmentOrderDto();
        ErrorCodes expectedError = ErrorCodes.RESOURCE_NOT_CREATED;
        HttpStatus expectedStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        when(shipmentService.placeOrder(request)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(post(ROOT_URL).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print());

        //then
        result.andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedError.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost" + ROOT_URL))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("POST"));
    }

    @Test
    void getShipmentByOrderId_resourceExists_dtoIsReturned() throws Exception {
        //given
        ShipmentDto request = ShipmentObjects.getShipmentOrderDto();
        request.setTrackingNumber(null);
        String id = UUID.randomUUID().toString();
        when(shipmentService.getShipmentByOrderId(id)).thenAnswer(answer -> {
            request.setOrderId(id);
            return Optional.of(ShipmentEntity.toEntity(request));
        });

        //when
        ResultActions result = mockMvc.perform(get(ROOT_ID_URL, id).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(request)));
    }

    @Test
    void getShipmentByOrderId_resourceDoesNotExist_resourceNotFoundErrorIsReturned() throws Exception {
        //given
        String id = UUID.randomUUID().toString();
        ErrorCodes expectedError = ErrorCodes.RESOURCE_NOT_FOUND;
        HttpStatus expectedStatus = HttpStatus.NOT_FOUND;
        when(shipmentService.getShipmentByOrderId(id)).thenReturn(Optional.empty());

        //when
        ResultActions result = mockMvc.perform(get(ROOT_ID_URL, id).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        result.andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedError.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost" + ROOT_URL + "/" + id))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    @Test
    void getShipmentByOrderId_invalidId_validationErrorIsReturned() throws Exception {
        //given
        String id = "im-soo-invalid";
        ErrorCodes expectedError = ErrorCodes.BAD_REQUEST;
        HttpStatus expectedStatus = HttpStatus.BAD_REQUEST;

        //when
        ResultActions result = mockMvc.perform(get(ROOT_ID_URL, id).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        verify(shipmentService, never()).getShipmentByOrderId(id);
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(String.format("%s Details: [%s]", expectedError.getErrorMessage(),
                        "Identifier is not valid UUID resource for 'Shipment'")))
                .andExpect(jsonPath(ERROR_URL_PATH).value("http://localhost" + ROOT_URL + "/" + id))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }
}