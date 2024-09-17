package com.marksandspencer.price.handler;


import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.exception.ConversionFailedException;
import com.marksandspencer.price.exception.DateFormatException;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.exception.ServerException;
import com.marksandspencer.price.exception.ValidationException;
import com.mongodb.MongoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;

import static org.springframework.web.context.request.RequestAttributes.SCOPE_REQUEST;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {
    private final Logger loggerObj = LoggerFactory.getLogger(this.getClass());

    private static final String COLON = "  :  ";

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleException(final Exception ex) {
        String errorRef = logError(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(DateFormatException.class)
    public ResponseEntity<MessageResponse> dateFormatExceptionhandler(final DateFormatException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoPriceFoundException.class)
    public ResponseEntity<MessageResponse> noPriceFoundExceptionHandler(final NoPriceFoundException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<MessageResponse> illegalArgumentExceptionHandler(final IllegalArgumentException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<MessageResponse> validationExceptionHandler(final ValidationException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConversionFailedException.class)
    public ResponseEntity<MessageResponse> conversionFailedExceptionHandler(final ConversionFailedException ex) {
        String infoRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<MessageResponse> methodArgumentTypeMismatchExceptionHandler(final MethodArgumentTypeMismatchException ex) {
        String infoRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ServerException.class)
    public ResponseEntity<MessageResponse> serverExceptionHandler(final ServerException ex) {
        String errorRef = logError(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(MongoException.class)
    public ResponseEntity<MessageResponse> internalServerErrorForDbDownExceptionHandler(final MongoException ex) {
        String errorRef = logError(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String infoRef = logInfo(ex);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()  + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        HttpHeaders customHeaders = new HttpHeaders();
        customHeaders.setContentType(MediaType.APPLICATION_JSON);

        String errorRef = logInfo(ex);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), customHeaders, HttpStatus.NOT_FOUND);

    }

    private String logError(Exception ex) {
        String errorRef = "Error Reference: " + UUID.randomUUID();
        loggerObj.error(errorRef, ex);
        return errorRef;
    }

    private String logInfo(Exception ex) {
        String infoRef = "Info Reference: " + UUID.randomUUID();
        //purposefully skipping this endpoint exception as its from prometheus which we don't use anymore
        if (!ex.getMessage().contains("No endpoint GET /metrics")) {
            loggerObj.info(infoRef, ex);
        }
        return infoRef;
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, SCOPE_REQUEST);
        }
        HttpHeaders customHeader = new HttpHeaders();
        customHeader.setContentType(MediaType.APPLICATION_JSON);
        String errorRef = logError(ex);
        HttpStatus httpStatus =  HttpStatus.valueOf(status.value());
        return new ResponseEntity<>(new MessageResponse(httpStatus.getReasonPhrase() + COLON + errorRef), customHeader, status);
    }

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String infoRef = logInfo(ex);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
    }
}

