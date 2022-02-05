package com.modernapi.chpt04.controller.handler;

import lombok.Getter;

@Getter
public enum ErrorCodes {
    GENERIC_ERROR("PACKT-0001", "The system is unable to complete the request. Contact system suppot."),
    HTTP_MEDIA_TYPE_NOT_SUPPORTED("PACKT-0002", "Requested media type is not supported. Please use application/json or application/xml as 'Content-Type' header value"),
    HTTP_MESSAGE_NOT_WRITABLE("PACKT-0003", "Missing 'Accept' header. Please add 'Accept' header."),
    HTTP_MEDIA_TYPE_NOT_ACCEPTABLE("PACKT-0004", "Requested 'Accept' header value is not supported. Please use application/json or application/xml as 'Accept' value."),
    JSON_PARSE_ERROR("PACKT-0005", "Make sure request payload should be a valid JSON object"),
    HTTP_MESSAGE_NOT_READABLE("PACKT-0006", "Make sure request payload should be a valid JSON or XML object according to 'Content-Type'."),
    BAD_REQUEST("PACKT-0007", "Make sure request payload is correct."),
    RESOURCE_NOT_CREATED("PACKT-0008", "Resource could not be created. Make sure request payload was correct and contact support."),
    RESOURCE_NOT_FOUND("PACKT-0009", "Resource could not be found. Please check whether passed identifier was correct.");

    private final String errorCode;
    private final String errorMessage;

    ErrorCodes(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }


}
