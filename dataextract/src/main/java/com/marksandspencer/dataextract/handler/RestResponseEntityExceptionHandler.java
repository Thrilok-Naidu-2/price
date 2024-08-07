package com.marksandspencer.dataextract.handler;


import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;

import static org.springframework.web.context.request.RequestAttributes.SCOPE_REQUEST;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {
    private final Logger loggerObj = LoggerFactory.getLogger(this.getClass());

    private static final String COLON = "  :  ";

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(final Exception ex) {
        String errorRef = logError(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), headers,  HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private String logError(Exception ex) {
        String errorRef = "Error Reference: " + UUID.randomUUID();
        loggerObj.error(errorRef, ex);
        return errorRef;
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(statusCode)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, SCOPE_REQUEST);
        }
        HttpHeaders customHeader = new HttpHeaders();
        customHeader.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = logError(ex);
        HttpStatus httpStatus =  HttpStatus.valueOf(statusCode.value());
        return new ResponseEntity<>(new ErrorResponse(httpStatus.getReasonPhrase() + COLON + errorRef), headers, statusCode);
    }

}

