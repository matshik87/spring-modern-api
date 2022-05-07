package com.modernapi.chpt04.utils;

import com.modernapi.chpt04.controller.handler.ErrorCodes;
import org.assertj.core.api.Condition;
import org.assertj.core.api.ObjectAssert;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class TestResources {
    public static final String ID_PATH = "$.id";
    public static final String ORDER_ID_PATH = "$.orderId";
    public static final String ERROR_CODE_PATH = "$.errorCode";
    public static final String ERROR_STATUS_PATH = "$.status";
    public static final String ERROR_MESSAGE_PATH = "$.message";
    public static final String ERROR_URL_PATH = "$.url";
    public static final String ERROR_REQUEST_METHOD_PATH = "$.reqMethod";

    public static final String APP_ROOT_PATH_PATTERN = "http://localhost%s";
    public static final String ORDERS_ROOT_URL = "/orders";
    public static final String ORDERS_WITH_ID_ROOT_URL = ORDERS_ROOT_URL + "/{id}";

    private TestResources() {

    }

    public static <T> ObjectAssert<ResponseEntity<List<T>>> assertListStatusCode(ResponseEntity<List<T>> response, HttpStatus statusCode, String message) {
        return assertThat(response).satisfies(new Condition<>(resp ->
                resp.getStatusCode() == statusCode, message, statusCode));
    }

    public static <T> ObjectAssert<ResponseEntity<T>> assertObjectStatusCode(ResponseEntity<T> response, HttpStatus statusCode, String errorMessage) {
        return assertThat(response).satisfies(new Condition<>(resp ->
                resp.getStatusCode() == statusCode, errorMessage, statusCode));
    }

    public static void validateValidationErrorMessages(ResultActions response, ResultMatcher responseCode, ErrorCodes expectedError,
                                                       HttpStatus expectedStatus, Supplier<String> exactErrorMessage,
                                                       String path, String method) throws Exception {
        response.andExpect(responseCode)
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(exactErrorMessage.get()))
                .andExpect(jsonPath(ERROR_URL_PATH).value(String.format(APP_ROOT_PATH_PATTERN, path)))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value(method));
    }

    public static void validateValidationErrorMessages(ResultActions response, ResultMatcher responseCode, ErrorCodes expectedError,
                                                       HttpStatus expectedStatus, Matcher<String> messageMatchers,
                                                       String path, String method) throws Exception {
        Matcher<String> expectedMessage = Matchers.allOf(startsWith("Make sure request payload is correct. Details:"),
                messageMatchers);
        response.andExpect(responseCode)
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath(ERROR_CODE_PATH).value(expectedError.getErrorCode()))
                .andExpect(jsonPath(ERROR_STATUS_PATH).value(expectedStatus.value()))
                .andExpect(jsonPath(ERROR_MESSAGE_PATH).value(expectedMessage))
                .andExpect(jsonPath(ERROR_URL_PATH).value(String.format(APP_ROOT_PATH_PATTERN, path)))
                .andExpect(jsonPath(ERROR_REQUEST_METHOD_PATH).value(method));
    }

    public static Matcher<String> stringContainsMatcher(String... args) {
        Iterator<String> messageIterator = Arrays.asList(args).iterator();
        Matcher<String> messageMatcher = Matchers.containsString(messageIterator.next());
        while (messageIterator.hasNext()) {
            messageMatcher = Matchers.allOf(messageMatcher, containsString(messageIterator.next()));
        }

        return messageMatcher;
    }
}
