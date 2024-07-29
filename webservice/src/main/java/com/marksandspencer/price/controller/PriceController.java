package com.marksandspencer.price.controller;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.FuturePriceListingByStartDate;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.exception.ServerException;
import com.marksandspencer.price.exception.ValidationException;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.DateUtility;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json"})
public class PriceController {

    private final PriceService priceService;

    private static final String NODE_ID = "NodeID ";

    private static final String ERROR_MSG = " is not a valid retail node ID";

    @Value("${price.postArticleRequestLimit}")
    private int postArticleRequestLimit;

    public int getPostArticleRequestLimit() {
        return postArticleRequestLimit;
    }

    public void setPostArticleRequestLimit(int postArticleRequestLimit) {
        this.postArticleRequestLimit = postArticleRequestLimit;
    }

    private Integer maximumPageSizeForPrice = 100;

    private    String schemaPath = "/contract/raml/requests/request-productIds.schema.json";

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    @Operation(summary = "Returns basic details of product")
    @RequestMapping(value = "/v1/{productId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<Price> getPriceByProductId(@PathVariable final String productId) {
        return new ResponseEntity<>(priceService.getPrice(productId), HttpStatus.OK);
    }

    @Operation(summary = "POST endpoint returns Prices details by ProductIds, StartDate And EndDate And PriceHierarchy")
    @RequestMapping(value = "/v1/retailPrice/{level}/{nodeId}", method = RequestMethod.POST, consumes = {"application/json"}, produces = "application/json")
    public ResponseEntity<List<Price>> getPricesByProductIdsAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final PriceEnums.Level level,
                                                                                                    @PathVariable final String nodeId,
                                                                                                    @RequestBody final ProductIds productIds,
                                                                                                    @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                                                    @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate,
                                                                                                    @RequestParam(value = "lastRetailPrice", required = false) final Boolean lastRetailPrice) {
        validateSearchRequest(productIds);
        if (!priceService.isValidNodeId(nodeId, level, Constant.RETAIL_PRICE)) {
            return new ResponseEntity(new MessageResponse(NODE_ID + nodeId + ERROR_MSG), HttpStatus.BAD_REQUEST);
        }


        DateUtility.validateDateRangeForPriceLevel(startDate, endDate, level);

        if (null != lastRetailPrice && lastRetailPrice) {
            return new ResponseEntity<>(priceService.getPricesByLastRetailPrice(productIds.getProductIds(), level, nodeId, startDate, endDate), HttpStatus.OK);
        }

        return new ResponseEntity<>(priceService.getPrices(productIds.getProductIds(), level, nodeId, startDate, endDate), HttpStatus.OK);
    }

    @Operation(summary = "GET endpoint returns Retail Prices details by ProductIds, StartDate And EndDate And PriceHierarchy")
    @RequestMapping(value = "/v1/retailPrice/{productId}/{level}/{nodeId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<Price> getPriceByProductIdAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final String productId,
                                                                                     @PathVariable final PriceEnums.Level level,
                                                                                     @PathVariable final String nodeId,
                                                                                     @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                                     @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {
        if (!priceService.isValidNodeId(nodeId, level, Constant.RETAIL_PRICE)) {
            return new ResponseEntity(new MessageResponse(NODE_ID + nodeId + ERROR_MSG), HttpStatus.BAD_REQUEST);
        }
        DateUtility.validateDateRangeForPriceLevel(startDate, endDate, level);
        return new ResponseEntity<>(priceService.getPrice(productId, level, nodeId, startDate, endDate), HttpStatus.OK);
    }

    @Operation(summary = "Returns currentRetailPrice of a product - The nodeID should be a store ID. If date is specified, will return data for that date else will return current price")
    @RequestMapping(value = "/v1/currentRetailPrice/{productId}/{nodeId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<com.marksandspencer.price.domain.mapper.objects.current.Price> getCurrentPriceByProductId(@PathVariable final String productId,
                                                     @PathVariable final String nodeId,
                                                     @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate date,
                                                     @RequestParam(value = "lastRetailPrice", required = false) final Boolean lastRetailPrice) {

        if (!priceService.isValidNodeId(nodeId, PriceEnums.Level.STORE, Constant.RETAIL_PRICE)) {
            return new ResponseEntity(new MessageResponse(NODE_ID + nodeId + " is not a store ID"), HttpStatus.BAD_REQUEST);
        }

        LocalDate dateForPrice = date;

        if (dateForPrice == null) {
            dateForPrice = LocalDate.now();
        }

        DateUtility.validateDateRangeForPriceLevel(dateForPrice, dateForPrice, PriceEnums.Level.STORE);
        if (null != lastRetailPrice && lastRetailPrice) {
            return new ResponseEntity<>(priceService.getLastRetailPrice(productId, PriceEnums.Level.STORE, nodeId, dateForPrice), HttpStatus.OK);
        }
        return new ResponseEntity<>(priceService.getCurrentPrice(productId, PriceEnums.Level.STORE, nodeId, dateForPrice), HttpStatus.OK);
    }

    @Operation(summary = "Returns Minimum Prices details by ProductIds, StartDate And EndDate And PriceHierarchy")
    @RequestMapping(value = "/v1/minPrice/{productId}/{level}/{nodeId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<Price> getMinPriceByProductIdAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final String productId,
                                                                                        @PathVariable final PriceEnums.Level level,
                                                                                        @PathVariable final String nodeId,
                                                                                        @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                                        @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {

        if (!priceService.isValidNodeId(nodeId, level, Constant.MIN_PRICE)) {
            return new ResponseEntity(new MessageResponse("Node ID " + nodeId + " is not a valid minPrice ID"), HttpStatus.BAD_REQUEST);
        }
        DateUtility.validateDateRangeForPriceLevel(startDate, endDate, level);
        return new ResponseEntity<>(priceService.getPrice(productId, level, nodeId, startDate, endDate), HttpStatus.OK);
    }

    // new endpoint for price listing by validfrom date

    @Operation(summary = "Returns Prices details by StartDate")
    @RequestMapping(value = "/v1/priceListByStartDate/{level}/{nodeId}", method = RequestMethod.GET, produces = "application/json")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page.")
            })
    public ResponseEntity<PageImpl<PriceListingByStartDate>> getPriceListByStartDate(@PathVariable final PriceEnums.Level level, @PathVariable final String nodeId,
                                                  @RequestParam(value = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                  @RequestParam(value = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate, final Pageable pageable) {
        if (pageable.getPageSize() > maximumPageSizeForPrice) {
            throw new ValidationException("Page size has exceeded the maximum limit of " + maximumPageSizeForPrice);
        }
        if (priceService.isValidStartDateRange(startDate, endDate)) {
            return new ResponseEntity<>((PageImpl<PriceListingByStartDate>) priceService.getPricesByStartDate(level, nodeId, startDate, endDate, pageable), HttpStatus.OK);
        } else {
            throw new ValidationException("Invalid date range inputted.");
        }
    }

    @Operation(summary = "Returns Future Price details by StartDate")
    @RequestMapping(value = "/v1/futurePriceByStartDate/{assortmentListType}/{level}/{nodeId}", method = RequestMethod.GET, produces = "application/json")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page.")
            })
    public ResponseEntity<PageImpl<FuturePriceListingByStartDate>> getFuturePriceByStartDate(@PathVariable final PriceEnums.AssortmentListTypeTarget assortmentListType, @PathVariable final PriceEnums.Level level, @PathVariable final String nodeId,
                                                    @RequestParam(value = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                    @RequestParam(value = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate, final Pageable pageable) {
        if (pageable.getPageSize() > maximumPageSizeForPrice) {
            throw new ValidationException("Page size has exceeded the maximum limit of " + maximumPageSizeForPrice);
        }

        if (!priceService.isValidNodeId(nodeId, level, Constant.RETAIL_PRICE)) {
            return new ResponseEntity(new MessageResponse("Node Id " + nodeId + " is not a valid retail node ID for the level"), HttpStatus.BAD_REQUEST);
        }

        if (priceService.isValidStartDateRangeForFuturePrice(startDate, endDate)) {
            return new ResponseEntity<>((PageImpl<FuturePriceListingByStartDate>) priceService.getFuturePriceByStartDate(assortmentListType, level, nodeId, startDate, endDate, pageable), HttpStatus.OK);
        } else {
            throw new ValidationException("Invalid date range inputted.");
        }
    }

    // new endpoint for price listing by lastRetailPrice

    @Operation(summary = "Returns Current Retail Price details for a set of ProductIds")
    @RequestMapping(value = "/v1/currentRetailPrice/{level}/{nodeId}", method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<List<com.marksandspencer.price.domain.mapper.objects.current.Price>> getLastRetailPriceByProductId(@PathVariable final PriceEnums.Level level,
                                                        @PathVariable final String nodeId,
                                                        @RequestBody final ProductIds productIds,
                                                        @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate date,
                                                        @RequestParam(value = "lastRetailPrice", required = false) final Boolean lastRetailPrice) {
        validateSearchRequest(productIds);
        if (!priceService.isValidNodeId(nodeId, level, Constant.RETAIL_PRICE)) {
            return new ResponseEntity(new MessageResponse(NODE_ID + nodeId + ERROR_MSG), HttpStatus.BAD_REQUEST);
        }


        LocalDate dateForPrice = date;

        if (dateForPrice == null) {
            dateForPrice = LocalDate.now();
        }

        DateUtility.validateDateRangeForPriceLevel(dateForPrice, dateForPrice, level);
        if (null != lastRetailPrice && lastRetailPrice) {
            return new ResponseEntity<>(priceService.getCurrentPricesByLastRetailPrice(productIds.getProductIds(), level, nodeId, dateForPrice), HttpStatus.OK);
        }
        return new ResponseEntity<>(priceService.getCurrentPrices(productIds.getProductIds(), level, nodeId, dateForPrice), HttpStatus.OK);
    }

    private void validateSearchRequest(ProductIds productIds) {
        try {
            final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(productIds, "resource:" + schemaPath);
            if (!report.isSuccess()) {
                throw new ValidationException(report.toString());
            }
        } catch (final IOException | ProcessingException e) {
            throw new ServerException("Unable to load json schema");
        }
    }

    @Deprecated(forRemoval = false)
    @Operation(summary = "Returns currentRetailPrice of a product - The nodeID should be a store ID.")
    @RequestMapping(value = "/v1/retail-prices/products/{productId}/nodes/{nodeId}/current-price", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<com.marksandspencer.price.domain.mapper.objects.current.Price> getCurrentPriceByProductIdWithoutDate(@PathVariable final String productId,
                                                                                                                               @PathVariable final String nodeId) {
        if (!priceService.isValidNodeId(nodeId, PriceEnums.Level.STORE, Constant.RETAIL_PRICE)) {
            return new ResponseEntity(new MessageResponse(NODE_ID + nodeId + " is not a store ID"), HttpStatus.BAD_REQUEST);
        }
        LocalDate dateForPrice = LocalDate.now();
        return new ResponseEntity<>(priceService.getCurrentPrice(productId, PriceEnums.Level.STORE, nodeId, dateForPrice), HttpStatus.OK);
    }


    @Operation(summary = "Returns currentRetailPrice of a product - The nodeID can be a store ID, Organization ID or PriceList.")
    @RequestMapping(value = "/v1/retail-prices/products/{productId}/levels/{level}/nodes/{nodeId}/current-price", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<com.marksandspencer.price.domain.mapper.objects.current.Price> getCurrentPriceByProductIdWithoutDateForAllLevels(@PathVariable final String productId,
                                                                                                                                           @PathVariable final PriceEnums.Level level,
                                                                                                                                           @PathVariable final String nodeId) {
        if (!priceService.isValidNodeId(nodeId, level, Constant.RETAIL_PRICE)) {
            return new ResponseEntity(new MessageResponse(NODE_ID + nodeId + ERROR_MSG), HttpStatus.BAD_REQUEST);
        }
        LocalDate dateForPrice = LocalDate.now();
        return new ResponseEntity<>(priceService.getCurrentPrice(productId, level, nodeId, dateForPrice), HttpStatus.OK);
    }
}