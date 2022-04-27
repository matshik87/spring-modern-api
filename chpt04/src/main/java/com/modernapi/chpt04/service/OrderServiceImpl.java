package com.modernapi.chpt04.service;

import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.repository.OrderRepository;
import com.modernapi.model.dto.ItemDto;
import com.modernapi.model.dto.OrderDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Service
@Transactional
public class OrderServiceImpl implements OrderService {
    private final CardService cardService;
    private final AddressService addressService;
    private final OrderRepository orderRepository;
    private final UserService userService;

    @Autowired
    public OrderServiceImpl(CardService cardService, AddressService addressService, OrderRepository orderRepository, UserService userService) {
        this.cardService = cardService;
        this.addressService = addressService;
        this.orderRepository = orderRepository;
        this.userService = userService;
    }

    @Override
    public Optional<OrderEntity> addOrder(OrderDto newOrder) {
        UserDetailsEntity userDetailsEntity = userService.getById(newOrder.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.USER, newOrder.getCustomerId()));
        AddressEntity addressEntity = addressService.getById(newOrder.getAddress().getId())
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.ADDRESS, newOrder.getAddress().getId()));
        CardEntity cardEntity = cardService.retrieveById(newOrder.getCard().getId())
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.CARD, newOrder.getCard().getId()));
        OrderEntity orderEntity = OrderEntity.builder()
                .customer(userDetailsEntity)
                .address(addressEntity)
                .card(cardEntity)
                .total(BigDecimal.valueOf(newOrder.getItems().stream().map(ItemDto::getTotal).reduce(0d, Double::sum)))
                .build();
        return Optional.of(orderRepository.save(orderEntity));
    }

    @Override
    public Iterable<OrderEntity> getOrdersByCustomerId(String customerId) {
        log.debug("Obtaining orders by customer id: {}", customerId);
        return orderRepository.findByCustomerId(convertToUUID(customerId));
    }

    @Override
    public Optional<OrderEntity> getByOrderId(String id) {
        log.debug("Retrieving order by id: {}", id);
        return orderRepository.findById(convertToUUID(id));
    }
}
