package com.modernapi.chpt04.utils;

import com.modernapi.chpt04.entity.ShipmentEntity;
import com.modernapi.model.dto.ShipmentDto;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class ShipmentObjects {

    public static final String CARRIER = "FedEx";

    private ShipmentObjects() {

    }

    public static ShipmentDto getShipmentOrderDto() {
        return ShipmentDto.builder()
                .carrier(CARRIER)
                .estDeliveryDate(Timestamp.valueOf(LocalDateTime.now()).toString())
                .trackingNumber("1234567")
                .build();
    }

    public static ShipmentEntity shipmentEntity() {
        return ShipmentEntity.builder()
                .estimatedDeliveryDate(Timestamp.valueOf(LocalDateTime.now()))
                .carrier(CARRIER)
                .build();
    }

}
