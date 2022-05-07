package com.modernapi.chpt04.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.service.OrderService;
import com.modernapi.chpt04.utils.OrderObjects;
import com.modernapi.chpt04.utils.TestResources;
import com.modernapi.model.dto.OrderDto;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static com.modernapi.chpt04.utils.TestResources.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {OrdersController.class})
class OrdersControllerValidationTest {
    private static final String CUSTOMER_ID = UUID.randomUUID().toString();
    private static final String CUSTOMER_ID_QUERY_PARAM = "customerId";


    @MockBean
    private OrderService orderService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void orderValidation_whenCustomerIdIsMissing_400IsReturned() throws Exception {
        //given
        OrderDto newOrder = OrderObjects.getNewOrderDto(CUSTOMER_ID);
        newOrder.setCustomerId(null);
        Matcher<String> expectedMessage = stringContainsMatcher("Order: Customer id must be provided",
                "'user' identifier must be provided");

        //when
        ResultActions response = mockMvc.perform(post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(newOrder)))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL, "POST");
    }

    @Test
    void orderValidation_whenAddressNodeIsMissing_400IsReturned() throws Exception {
        //given
        OrderDto newOrder = OrderObjects.getNewOrderDto(CUSTOMER_ID);
        newOrder.setAddress(null);
        Matcher<String> expectedMessage = stringContainsMatcher("Order: Address must be provided");

        //when
        ResultActions response = mockMvc.perform(post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(newOrder)))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL, "POST");
    }

    @Test
    void orderValidation_whenAddressIdIsMissing_400IsReturned() throws Exception {
        //given
        OrderDto newOrder = OrderObjects.getNewOrderDto(CUSTOMER_ID);
        newOrder.getAddress().setId(null);
        Matcher<String> expectedMessage = stringContainsMatcher("'address' identifier must be provided");

        //when
        ResultActions response = mockMvc.perform(post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(newOrder)))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL, "POST");
    }

    @Test
    void orderValidation_whenCardNodeIsMissing_400IsReturned() throws Exception {
        //given
        OrderDto newOrder = OrderObjects.getNewOrderDto(CUSTOMER_ID);
        newOrder.setCard(null);
        Matcher<String> expectedMessage = stringContainsMatcher("Order: Card Details must be provided");

        //when
        ResultActions response = mockMvc.perform(post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(newOrder)))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL, "POST");
    }

    @Test
    void orderValidation_whenCardIdIsMissing_400IsReturned() throws Exception {
        //given
        OrderDto newOrder = OrderObjects.getNewOrderDto(CUSTOMER_ID);
        newOrder.getCard().setId(null);
        Matcher<String> expectedMessage = stringContainsMatcher("'card' identifier must be provided");

        //when
        ResultActions response = mockMvc.perform(post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(newOrder)))
                .andDo(print());

        //then
        TestResources.validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL, "POST");
    }

    @Test
    void orderValidation_whenCustomerIdInCardIsMissing_400IsReturned() throws Exception {
        //given
        OrderDto newOrder = OrderObjects.getNewOrderDto(CUSTOMER_ID);
        newOrder.getCard().setUserId(null);
        Matcher<String> expectedMessage = stringContainsMatcher("'user' identifier must be provided");

        //when
        ResultActions response = mockMvc.perform(post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(newOrder)))
                .andDo(print());

        //then
        TestResources.validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL, "POST");
    }

    @Test
    void getOrdersByCustomerId_customerIdIsMissing_400IsReturned() throws Exception {
        //given
        Matcher<String> expectedMessage = stringContainsMatcher("Required String parameter 'customerId' is not present");

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_ROOT_URL))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL, "GET");
    }

    @Test
    void getOrdersByCustomerId_customerIdIsInvalid_400IsReturned() throws Exception {
        //given
        String invalidCustomerId = "invalid-id";
        Matcher<String> expectedMessage = stringContainsMatcher("Identifier is not valid UUID resource for 'Customer Id");

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_ROOT_URL)
                        .queryParam(CUSTOMER_ID_QUERY_PARAM, invalidCustomerId))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL, "GET");
    }

    @Test
    void getOrderById_orderIdIsInvalid_400IsReturned() throws Exception {
        //given
        String invalidCustomerId = "invalid-id";
        Matcher<String> expectedMessage = stringContainsMatcher("Identifier is not valid UUID resource for 'Order Id");

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_WITH_ID_ROOT_URL, invalidCustomerId))
                .andDo(print());

        //then
        validateValidationErrorMessages(response, status().isBadRequest(), ErrorCodes.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                expectedMessage, ORDERS_ROOT_URL + "/" + invalidCustomerId, "GET");
    }
}