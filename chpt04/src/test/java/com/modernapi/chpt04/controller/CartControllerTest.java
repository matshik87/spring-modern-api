package com.modernapi.chpt04.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.model.dto.CartDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {CartController.class})
class CartControllerTest {
    private static final String CART_ROOT_URL = "/carts/{customerId}";
    private static final String TEST_CUSTOMER_ID = "test-customer-id";

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void getCustomerCart_dummyCartIsReturned() throws Exception {
        //given
        int expectedStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        ErrorCodes expectedResponseError = ErrorCodes.GENERIC_ERROR;
        CartDto cart = CartDto.builder().customerId(TEST_CUSTOMER_ID).build();
        String expectedPayloadJson = objectMapper.writeValueAsString(cart);
        //when
        ResultActions result = mockMvc.perform(MockMvcRequestBuilders.get(CART_ROOT_URL, TEST_CUSTOMER_ID).accept(MediaType.APPLICATION_JSON))
                .andDo(print());
        //then
        result.andExpect(status().is(expectedStatusCode))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorCode").value(expectedResponseError.getErrorCode()))
                .andExpect(jsonPath("$.message").value(expectedResponseError.getErrorMessage()))
                .andExpect(jsonPath("$.url").value("http://localhost/carts/" + TEST_CUSTOMER_ID))
                .andExpect(jsonPath("$.reqMethod").value("GET"));
    }
}