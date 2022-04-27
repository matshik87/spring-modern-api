package com.modernapi.chpt04.service;


import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.model.dto.OrderDto;

import java.util.Optional;

public interface OrderService extends BaseService {
    Optional<OrderEntity> addOrder(OrderDto newOrder);

    Iterable<OrderEntity> getOrdersByCustomerId(String customerId);

    Optional<OrderEntity> getByOrderId(String id);
}
