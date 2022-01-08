package com.modernapi.chpt04.controller.handler;

import com.modernapi.model.dto.AddAddressDto;

public class ResourceNotCreatedException extends RuntimeException {

    public ResourceNotCreatedException(AddAddressDto newAddress) {
        super(createErrorMessage("Address", newAddress));
    }


    static String createErrorMessage(String resourceType, Object entity) {
        return String.format("'%s' was not created for entity: %s", resourceType, entity);
    }
}
