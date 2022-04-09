package com.modernapi.chpt04.service;

import com.modernapi.chpt04.config.AbstractDBConfig;
import com.modernapi.chpt04.entity.ShipmentEntity;
import com.modernapi.chpt04.repository.ShipmentRepository;
import com.modernapi.chpt04.utils.ShipmentObjects;
import com.modernapi.model.dto.ShipmentDto;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

import javax.transaction.Transactional;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = {AbstractDBConfig.DBInitialization.class})
@Transactional
class ShipmentServiceIT {
    @Autowired
    private ShipmentRepository repository;
    @Autowired
    private ShipmentService service;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void placeOrder_persistedShipmentIsReturnedInOptional() {
        //given
        ShipmentDto shipmentRequest = ShipmentObjects.getShipmentOrderDto();

        //when
        Optional<ShipmentEntity> result = service.placeOrder(shipmentRequest);

        //then
        assertThat(result)
                .isNotEmpty()
                .get()
                .satisfies(new Condition<>(entity -> entity.getId() != null
                        && shipmentRequest.getCarrier().equals(entity.getCarrier())
                        && shipmentRequest.getEstDeliveryDate().equals(entity.getEstimatedDeliveryDate().toString()),
                        "different entities"));
    }

    @Test
    void getShipmentByOrderId_shipmentExists_returnOptionalWithValue() {
        //given
        ShipmentEntity expectedEntity = repository.save(ShipmentObjects.shipmentEntity());
        String shipmentId = expectedEntity.getId().toString();

        //when
        Optional<ShipmentEntity> result = service.getShipmentByOrderId(shipmentId);

        //then
        assertThat(result)
                .isNotEmpty()
                .get()
                .isEqualTo(expectedEntity);
    }

    @Test
    void getShipmentByOrderId_shipmentdoesNotExist_returnEmptyOptional() {
        //given
        String shipmentId = UUID.randomUUID().toString();

        //when
        Optional<ShipmentEntity> result = service.getShipmentByOrderId(shipmentId);

        //then
        assertThat(result)
                .isEmpty();
    }

    @Test
    void getShipmentByOrderId_shipmentIdIsInvalid_returnEmptyOptional() {
        //given
        String shipmentId = "son-invalid-uuid";

        //when
        //then
        assertThatThrownBy(() -> service.getShipmentByOrderId(shipmentId))
                .isInstanceOf(IllegalArgumentException.class);
    }
}