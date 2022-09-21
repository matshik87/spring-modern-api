package com.modernapi.chpt04.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.modernapi.chpt04.Application;
import com.modernapi.chpt04.config.AbstractDBConfig;
import com.modernapi.chpt04.controller.handler.ErrorCodes;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.repository.AddressRepository;
import com.modernapi.chpt04.repository.CardRepository;
import com.modernapi.chpt04.repository.OrderRepository;
import com.modernapi.chpt04.service.OrderService;
import com.modernapi.chpt04.service.UserService;
import com.modernapi.chpt04.utils.OrderObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import com.modernapi.model.dto.OrderDto;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Optional;
import java.util.UUID;

import static com.modernapi.chpt04.utils.TestResources.APP_ROOT_PATH_PATTERN;
import static com.modernapi.chpt04.utils.TestResources.ERROR_CODE_PATH;
import static com.modernapi.chpt04.utils.TestResources.ERROR_MESSAGE_PATH;
import static com.modernapi.chpt04.utils.TestResources.ERROR_REQUEST_METHOD_PATH;
import static com.modernapi.chpt04.utils.TestResources.ERROR_STATUS_PATH;
import static com.modernapi.chpt04.utils.TestResources.ERROR_URL_PATH;
import static com.modernapi.chpt04.utils.TestResources.ID_PATH;
import static com.modernapi.chpt04.utils.TestResources.ORDERS_ROOT_URL;
import static com.modernapi.chpt04.utils.TestResources.ORDERS_WITH_ID_ROOT_URL;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = {Application.class, OrdersController.class}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrdersControllerIT extends AbstractDBConfig {

    @Autowired
    private OrderService orderService;
    @Autowired
    private UserService userService;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private OrderRepository orderRepository;
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    private String customerId;
    @Autowired
    private WebApplicationContext context;

    @BeforeEach
    void setUp() {
        Optional<UserDetailsEntity> user = userService.createUser(UserDetailsObjects.getAddJoeDoeDto());
        user.ifPresent(entity -> customerId = entity.getId().toString());
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @AfterEach
    void tearDown() {
        orderRepository.deleteAll();
        cardRepository.deleteAll();
        addressRepository.deleteAll();
        userService.deleteById(customerId);
    }

    @Test
    void addOrder_validNewOrderReceived_orderWasCreated() throws Exception {
        //given
        OrderDto requestBody = createDummyOrder();

        //when
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post(ORDERS_ROOT_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(requestBody)))
                .andDo(print());

        //then
        response.andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(ID_PATH).value(Matchers.not(Matchers.blankOrNullString())))
                .andExpect(jsonPath("$.customerId").value(Matchers.containsString(requestBody.getCustomerId())))
                .andExpect(jsonPath("$.card.id").value(Matchers.containsString(requestBody.getCard().getId())))
                .andExpect(jsonPath("$.card.userId").value(Matchers.containsString(requestBody.getCard().getUserId())))
                .andExpect(jsonPath("$.address.id").value(Matchers.containsString(requestBody.getAddress().getId())));
    }

    @Test
    void getOrdersByCustomerId_forExistingCustomer_orderAreReturned() throws Exception {
        //given
        UUID expectedOrderId = persistOrder(createDummyOrder());

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_ROOT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .queryParam("customerId", customerId))
                .andDo(print());

        //then
        response.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[*].id").value(expectedOrderId.toString()));
    }

    @Test
    void getOrderById_forExistingOrder_orderIsReturned() throws Exception {
        //given
        UUID expectedOrderId = persistOrder(createDummyOrder());

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_WITH_ID_ROOT_URL, expectedOrderId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        response.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(expectedOrderId.toString()));
    }

    @Test
    void getOrderById_forNonExistingOrder_404IsReturned() throws Exception {
        //given
        UUID orderId = UUID.randomUUID();
        HttpStatus responseStatus = HttpStatus.NOT_FOUND;
        ErrorCodes resourceNotFound = ErrorCodes.RESOURCE_NOT_FOUND;

        //when
        ResultActions response = mockMvc.perform(get(ORDERS_WITH_ID_ROOT_URL, orderId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print());

        //then
        response.andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(resourceNotFound.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(responseStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(resourceNotFound.getErrorMessage()))
                .andExpect(jsonPath(ERROR_URL_PATH).value(String.format(APP_ROOT_PATH_PATTERN, ORDERS_ROOT_URL + "/" + orderId)))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value("GET"));
    }

    OrderDto createDummyOrder() {
        OrderDto newOrderDto = OrderObjects.getNewOrderDto(customerId);
        String addressId = addressRepository.save(AddressEntity.dtoToEntity(newOrderDto.getAddress())).getId().toString();
        newOrderDto.getAddress().setId(addressId);
        String cardId = cardRepository.save(CardEntity.toEntity(newOrderDto.getCard(), userService.getById(newOrderDto.getCustomerId()).get()))
                .getId().toString();
        newOrderDto.getCard().setId(cardId);
        return newOrderDto;
    }

    UUID persistOrder(OrderDto orderDto) {
        return orderService.addOrder(orderDto).get().getId();
    }
}