package com.modernapi.chpt04.service;

import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.chpt04.repository.OrderRepository;
import com.modernapi.chpt04.utils.AddressObjects;
import com.modernapi.chpt04.utils.CardObjects;
import com.modernapi.chpt04.utils.OrderObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import com.modernapi.model.dto.OrderDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class})
class OrderServiceImplTest {
    private static final String customerId = UUID.randomUUID().toString();

    private OrderService orderService;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private AddressService addressService;
    @Mock
    private CardService cardService;
    @Mock
    private UserService userService;

    @BeforeEach
    void setUp() {
        this.orderService = new OrderServiceImpl(cardService, addressService, orderRepository, userService);
    }

    @Test
    void addOrder_customerWasNotFound_thenExceptionIsThrown() {
        //given
        OrderDto newOrderDto = OrderObjects.getNewOrderDto(customerId);
        when(userService.getById(customerId)).thenReturn(Optional.empty());

        //when
        //then
        assertThatThrownBy(() -> orderService.addOrder(newOrderDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ResourceType.USER.getMissingResourceMessage(customerId));
        verify(addressService, never()).getById(anyString());
        verify(cardService, never()).retrieveById(anyString());
        verify(orderRepository, never()).save(any(OrderEntity.class));
    }

    @Test
    void addOrder_addressWasNotFound_thenExceptionIsThrown() {
        //given
        OrderDto newOrderDto = mockOrderCreation();
        reset(addressService, cardService, orderRepository);

        //when
        //then
        assertThatThrownBy(() -> orderService.addOrder(newOrderDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ResourceType.ADDRESS.getMissingResourceMessage(newOrderDto.getAddress().getId()));
        verify(userService).getById(newOrderDto.getCustomerId());
        verify(addressService).getById(newOrderDto.getAddress().getId());
        verify(cardService, never()).retrieveById(anyString());
        verify(orderRepository, never()).save(any(OrderEntity.class));
    }

    @Test
    void addOrder_cardIdWasNotFound_thenExceptionIsThrown() {
        //given
        OrderDto newOrderDto = mockOrderCreation();
        reset(cardService, orderRepository);

        //when
        //then
        assertThatThrownBy(() -> orderService.addOrder(newOrderDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ResourceType.CARD.getMissingResourceMessage(newOrderDto.getCard().getId()));
        verify(userService).getById(newOrderDto.getCustomerId());
        verify(addressService).getById(newOrderDto.getAddress().getId());
        verify(cardService).retrieveById(newOrderDto.getCard().getId());
        verify(orderRepository, never()).save(any(OrderEntity.class));
    }

    @Test
    void addOrder_validNewOrder_orderIsRetrievable() {
        //given
        OrderDto newOrderDto = mockOrderCreation();

        //when
        Optional<OrderEntity> orderEntityOptional = orderService.addOrder(newOrderDto);

        //then
        verify(userService).getById(newOrderDto.getCustomerId());
        verify(addressService).getById(newOrderDto.getAddress().getId());
        verify(cardService).retrieveById(newOrderDto.getCard().getId());
        verify(orderRepository).save(orderEntityOptional.get());
    }

    @Test
    void getOrdersByCustomerId_customerDoesNotExist_emptyIterableIsReturned() {
        //given
        UUID dummyCustomerId = UUID.fromString(customerId);
        when(orderRepository.findByCustomerId(dummyCustomerId)).thenReturn(List.of());

        //when
        Iterable<OrderEntity> iterable = orderService.getOrdersByCustomerId(dummyCustomerId.toString());

        //then
        assertThat(iterable).isEmpty();
    }

    @Test
    void getOrdersByCustomerId_customerExists_customersOrdersAreReturned() {
        //given
        OrderEntity expectedEntity = OrderObjects.getOrderEntity(customerId);
        when(orderRepository.findByCustomerId(UUID.fromString(customerId)))
                .thenReturn(List.of(expectedEntity));

        //when
        Iterable<OrderEntity> iterable = orderService.getOrdersByCustomerId(customerId);

        //then
        assertThat(iterable)
                .isNotEmpty()
                .containsExactly(expectedEntity);
    }

    @Test
    void getByOrderId_orderExists_customersOrdersAreReturned() {
        //given
        UUID orderId = UUID.randomUUID();
        OrderEntity expectedEntity = OrderObjects.getOrderEntity(customerId);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(expectedEntity));

        //when
        Optional<OrderEntity> resultOptional = orderService.getByOrderId(orderId.toString());

        //then
        assertThat(resultOptional)
                .isNotEmpty()
                .get()
                .isEqualTo(expectedEntity);
    }

    @Test
    void getByOrderId_orderDoesNotExist_emptyOptionalIsReturned() {
        //given
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        //when
        Optional<OrderEntity> resultOptional = orderService.getByOrderId(orderId.toString());

        //then
        assertThat(resultOptional)
                .isEmpty();
    }

    OrderDto mockOrderCreation() {
        OrderDto newOrderDto = OrderObjects.getNewOrderDto(customerId);
        when(userService.getById(newOrderDto.getCustomerId()))
                .thenAnswer(answer -> Optional.of(UserDetailsObjects.getJoeDoeEntity(customerId)));
        when(addressService.getById(newOrderDto.getAddress().getId()))
                .thenReturn(Optional.of(AddressObjects.addressEntity(newOrderDto.getAddress().getId())));
        when(cardService.retrieveById(newOrderDto.getCard().getId())).thenReturn(Optional.of(CardObjects.getCardEntity(customerId)));
        when(orderRepository.save(any(OrderEntity.class)))
                .thenAnswer(answer -> answer.getArgument(0, OrderEntity.class));
        return newOrderDto;
    }
}