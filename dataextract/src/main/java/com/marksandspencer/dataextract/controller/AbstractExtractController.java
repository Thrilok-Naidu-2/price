package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.UUID;

public abstract class AbstractExtractController {

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected final DataExtractService dataExtractService;

    protected final ResponseBuilder responseBuilder;

    protected AbstractExtractController(
            DataExtractService dataExtractService,
            ResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }

    protected ResponseEntity<DataExtractResponse> getDataExtract()  {

        DataExtractStatus dataExtractStatus = dataExtractService.extractData();

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }


    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(Throwable throwable) {
        UUID uuid = UUID.randomUUID();

        logger.error("Caught by generic exception handler. Reference: " + uuid, throwable);

        DataExtractResponse dataExtractResponse = responseBuilder.createErrorReponse(ERROR_MESSAGE_HEAD + uuid);

        return new ResponseEntity<>(dataExtractResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
