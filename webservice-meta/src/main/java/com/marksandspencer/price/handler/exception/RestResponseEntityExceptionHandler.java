package com.marksandspencer.price.handler.exception;


import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.exception.NoInterfaceTypeFoundException;
import com.marksandspencer.price.exception.ValidationException;
import com.marksandspencer.price.exception.ServerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String COLON = "  :  ";

    private final Map<Class<? extends RuntimeException>, HttpStatus> exceptionHttpStatusMap;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public RestResponseEntityExceptionHandler() {
        Map<Class<? extends RuntimeException>, HttpStatus> exceptionHttpStatusMap = new HashMap(3);
        exceptionHttpStatusMap.put(ServerException.class, HttpStatus.INTERNAL_SERVER_ERROR);
        exceptionHttpStatusMap.put(ValidationException.class, HttpStatus.BAD_REQUEST);
        exceptionHttpStatusMap.put(NoInterfaceTypeFoundException.class, HttpStatus.NOT_FOUND);
        this.exceptionHttpStatusMap = Collections.unmodifiableMap(exceptionHttpStatusMap);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleException(final Exception ex) {
        String errorRef = logError(ex);
        return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), HttpStatus.INTERNAL_SERVER_ERROR);
    }


    @ExceptionHandler({ServerException.class, ValidationException.class, NoInterfaceTypeFoundException.class}) /* Make sure that the Runtime
    exceptions specified in this annotation have a corresponding HttpStatus set in exceptionHttpStatusMap variable*/
    public ResponseEntity<MessageResponse> customRuntimeExceptionsHandler(final RuntimeException ex) {
        String errorRef = logError(ex);
        return new ResponseEntity<MessageResponse>(new MessageResponse(ex.getMessage() + COLON + errorRef), this.exceptionHttpStatusMap.get(ex.getClass()));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatus status, WebRequest request) {

        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
        }
        String errorRef = logError(ex);
        return new ResponseEntity<Object>(new MessageResponse(status.getReasonPhrase() + COLON + errorRef), headers, status);
    }

    private String logError(Exception ex) {
        String errorRef = "Error Reference: " + UUID.randomUUID();
        logger.error(errorRef, ex);
        return errorRef;
    }

}
