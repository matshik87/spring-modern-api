package com.modernapi.chpt04.controller;

import com.modernapi.chpt04.controller.handler.ResourceNotCreatedException;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.ShipmentEntity;
import com.modernapi.chpt04.service.ShipmentService;
import com.modernapi.model.dto.ShipmentDto;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("shipping")
@Validated
public class ShippingController {
    private final ShipmentService shipmentService;

    @Autowired
    public ShippingController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }


    @PostMapping
    ResponseEntity<ShipmentDto> shipOrder(@RequestBody ShipmentDto shipmentDto) {
        log.info("Creating order: {}", shipmentDto);
        return ResponseEntity.ok(shipmentService.placeOrder(shipmentDto)
                .map(ShipmentEntity::toDto).orElseThrow(() -> new ResourceNotCreatedException(shipmentDto)));
    }

    @GetMapping("{id}")
    ResponseEntity<ShipmentDto> getShipmentByOrderId(@PathVariable("id") @ValidUUID("Shipment") String id) {
        log.info("Retrieving shipments identified by: {}", id);
        return ResponseEntity.ok(shipmentService.getShipmentByOrderId(id).map(ShipmentEntity::toDto)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.SHIPMENT, id)));
    }
}
