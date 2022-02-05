package com.modernapi.chpt04.controller.handler;

import lombok.Getter;


@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final ResourceType resourceType;
    private final String uuid;

    public ResourceNotFoundException(ResourceType resourceType, String id) {
        this.resourceType = resourceType;
        this.uuid = id;
    }

    @Override
    public String getMessage() {
        return resourceType.getMissingResourceMessage(uuid);
    }
}
