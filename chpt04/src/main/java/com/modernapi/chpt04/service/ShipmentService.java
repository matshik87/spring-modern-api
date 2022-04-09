package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.ShipmentEntity;
import com.modernapi.model.dto.ShipmentDto;

import java.util.Optional;

public interface ShipmentService extends BaseService {

    Optional<ShipmentEntity> placeOrder(ShipmentDto shipmentOrderDto);

    Optional<ShipmentEntity> getShipmentByOrderId(String orderId);
}
