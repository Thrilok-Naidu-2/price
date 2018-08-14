package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.MessageResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.PriceTypeValidator;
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

    private final PriceTypeValidator priceTypeValidator;

    private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    public ParallelPriceListController(
            @Qualifier("parallelDataextractService") final ParallelDataextractService parallelDataextractService,
            @Qualifier("parallelExtractResponseBuilder") final ResponseBuilder responseBuilder,
            @Qualifier("parallelPriceQueryHelper") final ParallelPriceQueryHelper parallelPriceQueryHelper,
            @Qualifier("priceTypeValidator") final PriceTypeValidator priceTypeValidator) {
        this.parallelDataextractService = parallelDataextractService;
        this.responseBuilder = responseBuilder;
        this.parallelPriceQueryHelper = parallelPriceQueryHelper;
        this.priceTypeValidator = priceTypeValidator;
    }

    @RequestMapping(value = "dataextract/retail", method = RequestMethod.GET)
    public ResponseEntity getRetailDataExtractForAzure(@RequestParam(value = "nodeId") final String nodeId, @RequestParam(value = "isStorePrice", required=false) final boolean isStorePrice ,
                                                       final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, PriceEnums.Group.RETAIL, PriceConstants.PRICELISTID, isStorePrice, request);
    }

    @RequestMapping(value = "dataextract/wholesale", method = RequestMethod.GET)
    public ResponseEntity getWholesaleDataExtractForAzure(@RequestParam(value = "nodeId") final String nodeId, final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, PriceEnums.Group.WHOLESALE, PriceConstants.PRICELISTID, false, request);
    }

    @RequestMapping(value = "dataextract/minPrice", method = RequestMethod.GET)
    public ResponseEntity getMinimumSellingPriceDataExtractForAzure(@RequestParam(value = "nodeId") final String nodeId, final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, PriceEnums.Group.MINIMUM_SELLING_PRICE, PriceConstants.PRICELISTID, false, request);
    }

    @RequestMapping(value = "dataextract/costPrice", method = RequestMethod.GET)
    public ResponseEntity getCostPriceDataExtractForAzure( final HttpServletRequest request) {
        return getDataExtractWithoutNodeValidation( PriceEnums.Group.COSTPRICE, PriceConstants.COSTPRICE, request);
    }

    private ResponseEntity getDataExtractWithoutNodeValidation(PriceEnums.Group group, String queryType, HttpServletRequest request) {
        final PriceRequest costpriceRequest = buildPriceRequest(group, queryType);
        return getDataExtract(costpriceRequest, request);
    }



    private ResponseEntity<DataExtractResponse> getDataExtractWithNodeValidation(final String nodeId, final PriceEnums.Group group, final String queryType, final boolean isStorePrice, final HttpServletRequest request) {
        final PriceRequest priceRequest = buildPriceRequest(nodeId, group, queryType, isStorePrice);
        if (priceTypeValidator.isValidPriceRequest(priceRequest)) {
            return getDataExtract(priceRequest, request);
        } else {
            return new ResponseEntity(new MessageResponse("NodeID " + nodeId + " is not a valid " + group.value() + " node ID"), HttpStatus.BAD_REQUEST);
        }
    }

    private ResponseEntity<DataExtractResponse> getDataExtract(final PriceRequest priceRequest, final HttpServletRequest request) {
        updateUrlAndDbQuery(priceRequest, request);
        final DataExtractStatus dataExtractStatus = parallelDataextractService.extractData(priceRequest);
        final DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        return new ResponseEntity<>(response, statusCode);
    }

    //TODO - should this be moved to service class ?
    private void updateUrlAndDbQuery(final PriceRequest priceRequest , final HttpServletRequest request) {
        final String url = (request.getQueryString() != null ? request.getRequestURI() + "?" + request.getQueryString() : request.getRequestURI() );
        priceRequest.setUrl(url);
        parallelPriceQueryHelper.getDbQueryAndUpdate(priceRequest);
    }

    private PriceRequest buildPriceRequest(final String nodeId, final PriceEnums.Group group, final String queryType, final boolean isStorePrice) {
        final PriceRequest priceRequest = new PriceRequest();
        priceRequest.setPriceListId(nodeId);
        priceRequest.setGroup(group);
        priceRequest.setQueryType(queryType);
        priceRequest.setStorePrice(isStorePrice);
        return priceRequest;
    }

    private PriceRequest buildPriceRequest( final PriceEnums.Group group, final String queryType) {
        final PriceRequest priceRequest = new PriceRequest();
        priceRequest.setGroup(group);
        priceRequest.setQueryType(queryType);

        return priceRequest;
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(final Throwable throwable) {
        final UUID uuid = UUID.randomUUID();
        logger.error("Caught by generic exception handler. Reference: " + uuid, throwable);
        final DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE_HEAD + uuid);
        return new ResponseEntity<>(dataExtractResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}