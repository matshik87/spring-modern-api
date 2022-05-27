package com.modernapi.chpt04.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.chpt04.service.OrderService;
import com.modernapi.chpt04.utils.OrderObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import com.modernapi.model.dto.OrderDto;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.modernapi.chpt04.utils.TestResources.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {OrdersController.class})
class OrdersControllerTest {

    @MockBean
    private OrderService orderService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;
    private final String customerId = UUID.randomUUID().toString();

    @Test
    void addOrder_validNewOrderReceived_orderWasCreated() throws Exception {
        //given
        OrderDto requestBody = OrderObjects.getNewOrderDto(customerId);
        String expectedOrderId = UUID.randomUUID().toString();
        when(orderService.addOrder(requestBody)).thenAnswer(answer -> {
            OrderDto body = answer.getArgument(0, OrderDto.class);
            body.setId(expectedOrderId);
            return Optional.of(OrderEntity.toEntity(body, UserDetailsObjects.getJoeDoeEntity(customerId)));
        });

        //when
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(requestBody)))
                .andDo(print());

        //then
        response.andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ID_PATH).value(Matchers.containsString(expectedOrderId)))
                .andExpect(jsonPath("$.customerId").value(Matchers.containsString(requestBody.getCustomerId())))
                .andExpect(jsonPath("$.card.id").value(Matchers.containsString(requestBody.getCard().getId())))
                .andExpect(jsonPath("$.card.userId").value(Matchers.containsString(requestBody.getCard().getUserId())))
                .andExpect(jsonPath("$.address.id").value(Matchers.containsString(requestBody.getAddress().getId())));
        verify(orderService).addOrder(any(OrderDto.class));
    }

    @Test
    void addOrder_resourceNotCreated_500IsReturned() throws Exception {
        //given
        OrderDto requestBody = OrderObjects.getNewOrderDto(customerId);
        when(orderService.addOrder(requestBody)).thenReturn(Optional.empty());

        //when
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(requestBody)))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, ErrorCodes.RESOURCE_NOT_CREATED, HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCodes.RESOURCE_NOT_CREATED::getErrorMessage, ORDERS_ROOT_URL, "POST");
        verify(orderService).addOrder(requestBody);
    }

    @Test
    void getOrdersByCustomerId_forExistingCustomer_orderAreReturned() throws Exception {
        //given
        OrderEntity orderEntity = OrderObjects.getOrderEntity(UUID.randomUUID().toString(), customerId);
        when(orderService.getOrdersByCustomerId(customerId)).thenReturn(List.of(orderEntity));

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_ROOT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .queryParam("customerId", customerId))
                .andDo(print());

        //then
        response.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[*].id").value(orderEntity.getId().toString()));
        verify(orderService).getOrdersByCustomerId(customerId);
    }

    @Test
    void getOrderById_forExistingOrder_orderIsReturned() throws Exception {
        //given
        UUID expectedOrderId = UUID.randomUUID();
        when(orderService.getByOrderId(expectedOrderId.toString())).thenAnswer(answer -> {
            String uuid = answer.getArgument(0, String.class);
            OrderEntity orderEntity = OrderObjects.getOrderEntity(UUID.randomUUID().toString(), customerId);
            orderEntity.setId(UUID.fromString(uuid));
            return Optional.of(orderEntity);
        });

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_WITH_ID_ROOT_URL, expectedOrderId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        response.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(expectedOrderId.toString()));
        verify(orderService).getByOrderId(expectedOrderId.toString());
    }

    @Test
    void getOrderById_forNonExistingOrder_404IsReturned() throws Exception {
        //given
        UUID orderId = UUID.randomUUID();
        when(orderService.getByOrderId(orderId.toString())).thenReturn(Optional.empty());
        HttpStatus responseStatus = HttpStatus.NOT_FOUND;
        ErrorCodes resourceNotFound = ErrorCodes.RESOURCE_NOT_FOUND;

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_WITH_ID_ROOT_URL, orderId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, resourceNotFound, responseStatus,
                resourceNotFound::getErrorMessage, ORDERS_ROOT_URL + "/" + orderId, "GET");
        verify(orderService).getByOrderId(orderId.toString());
    }

}