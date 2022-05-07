package com.modernapi.chpt04.controller;

import com.modernapi.chpt04.controller.handler.ResourceNotCreatedException;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.chpt04.service.OrderService;
import com.modernapi.model.dto.OrderDto;
import com.modernapi.model.dto.groups.DependencyCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.groups.Default;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@RestController
@RequestMapping("orders")
@Validated
public class OrdersController {
    private final OrderService orderService;

    @Autowired
    public OrdersController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    ResponseEntity<OrderDto> addOrder(@RequestBody @Validated({Default.class, DependencyCheck.class}) OrderDto newOrder) {
        log.info("Creating order: {}", newOrder);
        OrderEntity orderEntity = orderService.addOrder(newOrder).orElseThrow(() -> new ResourceNotCreatedException(newOrder));
        return ResponseEntity.status(HttpStatus.CREATED).body(orderEntity.toDto());
    }

    @GetMapping
    ResponseEntity<List<OrderDto>> getOrdersByCustomerId(@RequestParam("customerId") @ValidUUID("Customer Id") String customerId) {
        log.info("Obtaining orders by customer id: {}", customerId);
        return ResponseEntity.ok(StreamSupport.stream(orderService.getOrdersByCustomerId(customerId).spliterator(), false)
                .map(OrderEntity::toDto).collect(Collectors.toList()));
    }

    @GetMapping("{id}")
    ResponseEntity<OrderDto> getOrderById(@PathVariable("id") @ValidUUID("Order Id") String orderId) {
        log.info("Obtaining order by id: {}", orderId);
        OrderEntity orderEntity = orderService.getByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.ORDER, orderId));
        return ResponseEntity.ok(orderEntity.toDto());
    }
}
