package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.ShipmentEntity;
import com.modernapi.chpt04.repository.ShipmentRepository;
import com.modernapi.model.dto.ShipmentDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class ShipmentServiceImpl implements ShipmentService {
    private final ShipmentRepository repository;

    @Autowired
    public ShipmentServiceImpl(ShipmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ShipmentEntity> placeOrder(ShipmentDto shipmentOrderDto) {
        return Optional.of(repository.save(ShipmentEntity.toEntity(shipmentOrderDto)));
    }

    @Override
    public Optional<ShipmentEntity> getShipmentByOrderId(String id) {
        log.debug("Retrieving shipment by order id: {}", id);
        UUID orderId = convertToUUID(id);
        return repository.findById(orderId);
    }
}
