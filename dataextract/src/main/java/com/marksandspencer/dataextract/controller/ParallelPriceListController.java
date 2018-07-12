package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;


@RestController
@RequestMapping(value = "/api/prices/v1")
public class ParallelPriceListController {

    private final ParallelDataextractService parallelDataextractService;

    private final ResponseBuilder responseBuilder;


    private ParallelPriceQueryHelper parallelPriceQueryHelper;

    private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    public ParallelPriceListController(
            @Qualifier("parallelDataextractService") final ParallelDataextractService parallelDataextractService,
            @Qualifier("parallelExtractResponseBuilder") final ResponseBuilder responseBuilder,
            @Qualifier("parallelPriceQueryHelper") final ParallelPriceQueryHelper parallelPriceQueryHelper) {
        this.parallelDataextractService = parallelDataextractService;
        this.responseBuilder = responseBuilder;
        this.parallelPriceQueryHelper = parallelPriceQueryHelper;
    }

    @RequestMapping(value = "dataextract/pricelist", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtractForAzure(@RequestParam(value = "priceListId") final String priceListId , final HttpServletRequest request) {
        final PriceRequest priceRequest = new PriceRequest();
        priceRequest.setPriceListId(priceListId);
        priceRequest.setQueryType(PriceConstants.PRICELISTID);

        updateUrlAndDbQuery(priceRequest , request );
        final DataExtractStatus dataExtractStatus = parallelDataextractService.extractData(priceRequest);
        final DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        return new ResponseEntity<>(response, statusCode);
    }

    //TODO - should this be moved to service class ?
    private void updateUrlAndDbQuery(final PriceRequest priceRequest , final HttpServletRequest request) {
        final String url = request.getRequestURI() + "?" + request.getQueryString();
        priceRequest.setUrl(url);
        parallelPriceQueryHelper.getDbQueryAndUpdate(priceRequest);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(final Throwable throwable) {
        final UUID uuid = UUID.randomUUID();
        logger.error("Caught by generic exception handler. Reference: " + uuid, throwable);
        final DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE_HEAD + uuid);
        return new ResponseEntity<>(dataExtractResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
