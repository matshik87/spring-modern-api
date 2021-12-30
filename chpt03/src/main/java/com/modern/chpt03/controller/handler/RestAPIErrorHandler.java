package com.modern.chpt03.controller.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.json.JsonParseException;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ExceptionHandlerExceptionResolver;

import javax.servlet.http.HttpServletRequest;
import java.util.Locale;

import static org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace;

@Slf4j
@ControllerAdvice
public class RestAPIErrorHandler extends ExceptionHandlerExceptionResolver {
    private final MessageSource messageSource;

    @Autowired
    public RestAPIErrorHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler({Exception.class})
    ResponseEntity<AppError> handleGeneralException(Exception exception, HttpServletRequest request, Locale locale) {

        logErrorMessage("General Error handling", request, exception, locale);
        HttpStatus responseStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        AppError error = new AppError(ErrorCodes.GENERIC_ERROR, responseStatus, request);
        return ResponseEntity.status(responseStatus).body(error);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<AppError> handleHttpMediaTypeNotSupportedException(HttpServletRequest request,
                                                                             HttpMediaTypeNotSupportedException ex,
                                                                             Locale locale) {
        logErrorMessage("Type not supported", request, ex, locale);
        HttpStatus responseStatus = HttpStatus.UNSUPPORTED_MEDIA_TYPE;
        AppError error = new AppError(ErrorCodes.HTTP_MEDIA_TYPE_NOT_SUPPORTED, responseStatus, request);
        return ResponseEntity.status(responseStatus).body(error);
    }

    @ExceptionHandler(HttpMessageNotWritableException.class)
    public ResponseEntity<AppError> handleHttpMessageNotWritableException(HttpServletRequest request,
                                                                          HttpMessageNotWritableException ex,
                                                                          Locale locale) {
        logErrorMessage("Http message not writable", request, ex, locale);
        AppError error = new AppError(ErrorCodes.HTTP_MESSAGE_NOT_WRITABLE, HttpStatus.UNSUPPORTED_MEDIA_TYPE, request);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<AppError> handleHttpMediaTypeNotAcceptableException(HttpServletRequest request,
                                                                              HttpMediaTypeNotAcceptableException ex,
                                                                              Locale locale) {
        logErrorMessage("Http media type not acceptable", request, ex, locale);
        AppError error = new AppError(ErrorCodes.HTTP_MEDIA_TYPE_NOT_ACCEPTABLE, HttpStatus.UNSUPPORTED_MEDIA_TYPE, request);
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<AppError> handleHttpMessageNotReadableException(HttpServletRequest request,
                                                                          HttpMessageNotReadableException ex,
                                                                          Locale locale) {
        logErrorMessage("Http message not readable", request, ex, locale);
        AppError error = new AppError(ErrorCodes.HTTP_MESSAGE_NOT_READABLE, HttpStatus.NOT_ACCEPTABLE, request);
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(JsonParseException.class)
    public ResponseEntity<AppError> handleJsonParseException(HttpServletRequest request,
                                                             JsonParseException ex,
                                                             Locale locale) {
        logErrorMessage("Json Parse exception", request, ex, locale);
        AppError error = new AppError(ErrorCodes.JSON_PARSE_ERROR, HttpStatus.NOT_ACCEPTABLE, request);
        log.info("JsonParseException :: request.getMethod(): " + request.getMethod());
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private void logErrorMessage(String logLabel, HttpServletRequest request, Exception ex, Locale locale) {
        log.error("{}: - locale: {}, message: {}, stacktrace: {}", logLabel, locale, ex.getMessage(), getStackTrace(ex));
        log.info("{} :: request method: {}", ex.getClass().getSimpleName(), request.getMethod());
    }
}
