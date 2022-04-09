package com.modernapi.chpt04.controller.handler;

import com.modernapi.model.dto.AddressDto;
import com.modernapi.model.dto.CardDto;
import com.modernapi.model.dto.ShipmentDto;
import com.modernapi.model.dto.UserDto;

public class ResourceNotCreatedException extends RuntimeException {

    public ResourceNotCreatedException(AddressDto newAddress) {
        super(createErrorMessage("Address", newAddress));
    }

    public ResourceNotCreatedException(UserDto userDto) {
        super(createErrorMessage("User", userDto));
    }

    public ResourceNotCreatedException(CardDto cardDto) {
        super(createErrorMessage("Card", cardDto));
    }

    public ResourceNotCreatedException(ShipmentDto shipmentDto) {
        super(createErrorMessage("Shipment", shipmentDto));
    }


    static String createErrorMessage(String resourceType, Object entity) {
        return String.format("'%s' was not created for entity: %s", resourceType, entity);
    }
}
