package com.modernapi.chpt04.service;

import com.modernapi.chpt04.config.AbstractDBConfig;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.repository.AddressRepository;
import com.modernapi.chpt04.repository.CardRepository;
import com.modernapi.chpt04.repository.ItemRepository;
import com.modernapi.chpt04.repository.OrderRepository;
import com.modernapi.chpt04.utils.OrderObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import com.modernapi.model.dto.ItemDto;
import com.modernapi.model.dto.OrderDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = {AbstractDBConfig.DBInitialization.class})
@Transactional
class OrderServiceImplIT extends AbstractDBConfig {
    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private UserService userService;
    private String customerId;

    @BeforeEach
    void setUp() {
        Optional<UserDetailsEntity> user = userService.createUser(UserDetailsObjects.getAddJoeDoeDto());
        user.ifPresent(entity -> customerId = entity.getId().toString());
    }

    @AfterEach
    void tearDown() {
        orderRepository.deleteAll();
        addressRepository.deleteAll();
        itemRepository.deleteAll();
        cardRepository.deleteAll();
        userService.deleteById(customerId);
    }

    @Test
    void addOrder_customerWasNotFound_thenExceptionIsThrown() {
        //given
        String dummyCustomerId = UUID.randomUUID().toString();
        OrderDto newOrderDto = OrderObjects.getNewOrderDto(dummyCustomerId);

        //when
        //then
        assertThatThrownBy(() -> orderService.addOrder(newOrderDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ResourceType.USER.getMissingResourceMessage(dummyCustomerId));
    }

    @Test
    void addOrder_addressWasNotFound_thenExceptionIsThrown() {
        //given
        OrderDto newOrderDto = OrderObjects.getNewOrderDto(customerId);

        //when
        //then
        assertThatThrownBy(() -> orderService.addOrder(newOrderDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ResourceType.ADDRESS.getMissingResourceMessage(newOrderDto.getAddress().getId()));
    }

    @Test
    void addOrder_cardIdWasNotFound_thenExceptionIsThrown() {
        //given
        OrderDto newOrderDto = OrderObjects.getNewOrderDto(customerId);
        newOrderDto.setAddress(addressRepository.save(AddressEntity.dtoToEntity(newOrderDto.getAddress())).toDto());

        //when
        //then
        assertThatThrownBy(() -> orderService.addOrder(newOrderDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ResourceType.CARD.getMissingResourceMessage(newOrderDto.getCard().getId()));
    }

    @Test
    void addOrder_validNewOrder_orderIsRetrievable() {
        //given
        OrderDto newOrderDto = createDummyOrder();

        //when
        Optional<OrderEntity> orderEntityOptional = orderService.addOrder(newOrderDto);

        //then
        OrderEntity persistedOrder = orderEntityOptional.get();
        assertThat(orderEntityOptional)
                .isNotEmpty();
        assertThat(persistedOrder)
                .isEqualTo(orderRepository.findById(persistedOrder.getId()).get());
    }

    @Test
    void getOrdersByCustomerId_customerDoesNotExist_emptyIterableIsReturned() {
        //given
        String dummyCustomerId = UUID.randomUUID().toString();

        //when
        Iterable<OrderEntity> iterable = orderService.getOrdersByCustomerId(dummyCustomerId);

        //then
        assertThat(iterable).isEmpty();
    }

    @Test
    void getOrdersByCustomerId_customerExists_customersOrdersAreReturned() {
        //given
        persistOrder(createDummyOrder());
        Iterable<OrderEntity> allOrders = orderRepository.findAll();

        //when
        Iterable<OrderEntity> iterable = orderService.getOrdersByCustomerId(customerId);

        //then
        assertThat(iterable)
                .isNotEmpty()
                .isEqualTo(allOrders);
    }

    @Test
    void getByOrderId_orderExists_customersOrdersAreReturned() {
        //given
        UUID orderId = persistOrder(createDummyOrder());
        OrderEntity expectedOrder = orderRepository.findById(orderId).get();

        //when
        Optional<OrderEntity> resultOptional = orderService.getByOrderId(orderId.toString());

        //then
        assertThat(resultOptional)
                .isNotEmpty()
                .get()
                .isEqualTo(expectedOrder);
    }

    @Test
    void getByOrderId_orderDoesNotExist_emptyOptionalIsReturned() {
        //given
        UUID orderId = UUID.randomUUID();

        //when
        Optional<OrderEntity> resultOptional = orderService.getByOrderId(orderId.toString());

        //then
        assertThat(resultOptional)
                .isEmpty();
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
        UserDetailsEntity userDetailsEntity = userService.getById(orderDto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.USER, orderDto.getCustomerId()));
        AddressEntity addressEntity = addressRepository.findById(UUID.fromString(orderDto.getAddress().getId()))
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.ADDRESS, orderDto.getAddress().getId()));
        CardEntity cardEntity = cardRepository.findById(UUID.fromString(orderDto.getCard().getId()))
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.CARD, orderDto.getCard().getId()));
        OrderEntity orderEntity = OrderEntity.builder()
                .customer(userDetailsEntity)
                .address(addressEntity)
                .card(cardEntity)
                .total(BigDecimal.valueOf(orderDto.getItems().stream().map(ItemDto::getTotal).reduce(0d, Double::sum)))
                .build();
        return orderRepository.save(orderEntity).getId();
    }
}