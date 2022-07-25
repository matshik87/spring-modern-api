package com.modernapi.chpt04.controller.handler;

import lombok.Getter;

@Getter
public class NotAuthorizedException extends RuntimeException {

    private final ResourceType resourceType;
    private final String uuid;

    public NotAuthorizedException(ResourceType resourceType, String id) {
        this.resourceType = resourceType;
        this.uuid = id;
    }

    @Override
    public String getMessage() {
        return String.format("No authorization attempt for %s identified by %s", resourceType.getResourceName(), uuid);
    }
}
