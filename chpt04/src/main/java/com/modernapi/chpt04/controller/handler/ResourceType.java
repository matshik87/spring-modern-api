package com.modernapi.chpt04.controller.handler;

public enum ResourceType {

    USER("user"),
    ADDRESS("address"),
    CARD("card"),
    SHIPMENT("shipment"),
    ORDER("order");

    private final String resourceName;

    ResourceType(String resourceName) {
        this.resourceName = resourceName;
    }

    public String getMissingResourceMessage(String uuid) {
        return String.format("Error: '%s' identified by %s could not be found.", resourceName, uuid);
    }

    public String getResourceName() {
        return resourceName;
    }
}
