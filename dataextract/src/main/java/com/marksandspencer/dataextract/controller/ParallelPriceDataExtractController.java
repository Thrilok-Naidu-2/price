package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.MessageResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.PriceRequestBuilder;
import com.marksandspencer.dataextract.helper.PriceTypeValidator;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.service.PriceProcessorHelper;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.MissingServletRequestParameterException;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;


@RestController
@RequestMapping(value = "/api/prices/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class ParallelPriceDataExtractController {

    @Value("${processing.parallelpriceextract.priceListByStartDateExtractInterval}")
    private int priceListByStartDateExtractInterval;

    private final ParallelDataextractService parallelDataextractService;

    private final ResponseBuilder responseBuilder;

    private final PriceTypeValidator priceTypeValidator;

    private final ParallelPriceQueryHelper parallelPriceQueryHelper;

    private final PriceProcessorHelper priceProcessorHelper;

    private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    public static final String BAD_REQUEST_ERROR_MESSAGE = "Bad Request. Reference: ";

    public static final String PRICELIST_BY_START_DATE = "PriceListByStartDate";

    public ParallelPriceDataExtractController(
            @Qualifier("parallelDataextractService") final ParallelDataextractService parallelDataextractService,
            @Qualifier("parallelExtractResponseBuilder") final ResponseBuilder responseBuilder,
            @Qualifier("priceTypeValidator") final PriceTypeValidator priceTypeValidator,
            @Qualifier("parallelPriceQueryHelper") final ParallelPriceQueryHelper parallelPriceQueryHelper,
            @Qualifier("priceProcessorHelper") final  PriceProcessorHelper priceProcessorHelper) {
        this.parallelDataextractService = parallelDataextractService;
        this.responseBuilder = responseBuilder;
        this.priceTypeValidator = priceTypeValidator;
        this.parallelPriceQueryHelper = parallelPriceQueryHelper;
        this.priceProcessorHelper = priceProcessorHelper;
    }

    @RequestMapping(value = "dataextract/retail", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getRetailDataExtract(@RequestParam(value = "nodeId") final String nodeId, @RequestParam(value = "includeStorePrice", required = false) final boolean isStorePrice ,
                                                       final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, null, PriceEnums.Group.RETAIL, PriceConstants.NODEID, isStorePrice, PriceEnums.PriceType.MERGED_PRICE, request);
    }

    @RequestMapping(value = "dataextract/wholesale", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getWholesaleDataExtract(@RequestParam(value = "nodeId") final String nodeId, final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, null, PriceEnums.Group.WHOLESALE, PriceConstants.NODEID, false, PriceEnums.PriceType.MERGED_PRICE, request);
    }

    @RequestMapping(value = "dataextract/minPrice", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getMinimumSellingPriceDataExtract(@RequestParam(value = "nodeId") final String nodeId, final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, null, PriceEnums.Group.MINIMUM_SELLING_PRICE, PriceConstants.NODEID, false, PriceEnums.PriceType.MERGED_PRICE, request);
    }

    @RequestMapping(value = "dataextract/retail/deltas", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getRetailDeltasDataExtract(@RequestParam(value = "nodeId") final String nodeId, @RequestParam(value = "includeStorePrice", required = false) final boolean isStorePrice ,
                                               @RequestParam(value = "updatedSince") final String updatedSince, final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, updatedSince, PriceEnums.Group.RETAIL, PriceConstants.NODEID, isStorePrice, PriceEnums.PriceType.MERGED_PRICE, request);
    }

    @RequestMapping(value = "dataextract/wholesale/deltas", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getWholeSaleDeltasDataExtract(@RequestParam(value = "nodeId") final String nodeId,
                                                     @RequestParam(value = "updatedSince") final String updatedSince, final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, updatedSince, PriceEnums.Group.WHOLESALE, PriceConstants.NODEID, false, PriceEnums.PriceType.MERGED_PRICE, request);
    }

    @RequestMapping(value = "dataextract/minPrice/deltas", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getMinPriceDeltasDataExtract(@RequestParam(value = "nodeId") final String nodeId,
                                                     @RequestParam(value = "updatedSince") final String updatedSince, final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, updatedSince, PriceEnums.Group.MINIMUM_SELLING_PRICE, PriceConstants.NODEID, false, PriceEnums.PriceType.MERGED_PRICE, request);
    }

    @RequestMapping(value = "dataextract/costPrice", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getCostPriceDataExtract( final HttpServletRequest request) {
        return getDataExtractWithoutNodeValidation( PriceEnums.Group.COSTPRICE, PriceConstants.COSTPRICE, request);
    }

    @RequestMapping(value = "dataextract/priceListByStartDate/{level}", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getPriceListByStartDate(@PathVariable final String level, @RequestParam(value = "nodeId") final String nodeId,
                                                  @RequestParam(value = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final String startDate,
                                                  @RequestParam(value = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final String endDate, final HttpServletRequest request) {

        if ( (null != startDate && !DataExtractTimeUtils.isValidDateValue(startDate)) || (null != endDate && !DataExtractTimeUtils.isValidDateValue(endDate))) {
            return new ResponseEntity(new MessageResponse("Unsupported Date/DateTime Format. Only following ISO Format is supported [yyyy-MM-dd'."), HttpStatus.BAD_REQUEST);
        }
        if (DataExtractTimeUtils.isValidStartDateRange(startDate, endDate)) {
            return getDataExtractPriceListByStartDate(nodeId, startDate, endDate, request);
        } else {
            return new ResponseEntity(new MessageResponse("Invalid date range inputted."), HttpStatus.BAD_REQUEST);
        }
    }

    @RequestMapping(value = "dataextract/retail/basePrices", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getRetailVkp0PriceDataExtract(@RequestParam(value = "nodeId") final String nodeId,
                                               final HttpServletRequest request) {
        return getDataExtractWithNodeValidation(nodeId, null, PriceEnums.Group.RETAIL, PriceConstants.NODEID, false, PriceEnums.PriceType.BASE_PRICE, request);
    }

    private ResponseEntity<DataExtractResponse> getDataExtractWithoutNodeValidation(PriceEnums.Group group, String queryType, HttpServletRequest request) {
        final PriceRequest costPriceRequest =  new PriceRequestBuilder(this.parallelPriceQueryHelper, this.priceProcessorHelper).group(group)
                .queryType(queryType)
                .url(getRequestUrl(request))
                .build();
        return getDataExtract(costPriceRequest);
    }

    private ResponseEntity<DataExtractResponse> getDataExtractWithNodeValidation(final String nodeId, final String updatedSince, final PriceEnums.Group group, final String queryType, final boolean isStorePrice,  final PriceEnums.PriceType priceType, final HttpServletRequest request) {
        if ( null != updatedSince && !DataExtractTimeUtils.isValidDate(updatedSince)) {
            return new ResponseEntity(new MessageResponse(updatedSince + " is an unsupported Date/DateTime Format. Only following ISO Format is supported [yyyy-MM-dd'T'HH:mm:ss.SSSZ]."), HttpStatus.BAD_REQUEST);
        }
        final PriceRequest priceRequest = new PriceRequestBuilder(this.parallelPriceQueryHelper, this.priceProcessorHelper).group(group).queryType(queryType).priceType(priceType)
                .nodeId(nodeId).url(getRequestUrl(request)).updatedSince(updatedSince).isStorePrice(isStorePrice)
                .build();
        if (priceTypeValidator.isValidPriceRequest(priceRequest)) {
            return getDataExtract(priceRequest);
        } else {
            return new ResponseEntity(new MessageResponse("NodeID " + nodeId + " is not a valid " + group.value() + " node ID"), HttpStatus.BAD_REQUEST);
        }
    }

    private ResponseEntity<DataExtractResponse> getDataExtractPriceListByStartDate(final String nodeId, final String startDate, final String endDate, HttpServletRequest request) {
        final PriceRequest priceRequest = new PriceRequestBuilder(this.parallelPriceQueryHelper, this.priceProcessorHelper).group(PriceEnums.Group.RETAIL).queryType("NODEID")
                .nodeId(nodeId).url(getRequestUrl(request)).startDate(startDate).endDate(endDate)
                .priceListByStartDateBuild();
        priceRequest.setPriceListByStartDate(true);
        priceRequest.setExtractName(PRICELIST_BY_START_DATE);
        if (priceTypeValidator.isValidPriceRequest(priceRequest)) {
            return getDataExtract(priceRequest);
        } else {
            return new ResponseEntity(new MessageResponse("NodeID " + nodeId + " is not a valid " + PriceEnums.Group.RETAIL.value() + " node ID"), HttpStatus.BAD_REQUEST);
        }
    }

    private ResponseEntity<DataExtractResponse> getDataExtract(final PriceRequest priceRequest) {
        final DataExtractStatus dataExtractStatus = parallelDataextractService.extractData(priceRequest);
        final DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus, priceRequest.getExtractName());
        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        return new ResponseEntity<>(response, statusCode);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(final Throwable throwable) {
        final UUID uuid = UUID.randomUUID();
        logger.error("Caught by generic exception handler. Reference: {} {}" , uuid, throwable);
        final DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE_HEAD + uuid);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(dataExtractResponse, headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<DataExtractResponse> requiredParamExceptionHandler(final MissingServletRequestParameterException exception) {
        final UUID uuid = UUID.randomUUID();
        logger.info("Caught by missing request parameter exception handler. Reference: {} {}" , uuid, exception);
        final DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(BAD_REQUEST_ERROR_MESSAGE + uuid);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(dataExtractResponse, headers, HttpStatus.BAD_REQUEST);
    }

    private String getRequestUrl(final HttpServletRequest request) {
        return request.getQueryString() != null ? request.getRequestURI() + "?" + request.getQueryString() : request.getRequestURI();
    }
}