package com.marksandspencer.price.controller;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.exception.ServerException;
import com.marksandspencer.price.exception.ValidationException;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.WholesalePriceService;
import com.marksandspencer.price.utility.DateUtility;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Value;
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
public class WholesalePriceController {

    private final WholesalePriceService wholesalePriceService;

    private final PriceService priceService;

    @Value("${price.postArticleRequestLimit}")
    private int postArticleRequestLimit;

    public int getPostArticleRequestLimit() {
        return postArticleRequestLimit;
    }

    public void setPostArticleRequestLimit(int postArticleRequestLimit) {
        this.postArticleRequestLimit = postArticleRequestLimit;
    }

    private    String schemaPath = "/contract/raml/requests/request-productIds.schema.json";

    public WholesalePriceController(WholesalePriceService wholesalePriceService, PriceService priceService) {
        this.wholesalePriceService = wholesalePriceService;
        this.priceService = priceService;
    }

    @Operation(summary = "This endpoint returns wholesalePrice of items with productId, level and nodeId as input")
    @RequestMapping(value = "/v1/wholesalePrice/{productId}/{level}/{nodeId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<Price> getWholesalePriceByProductIdAndNodeId(@PathVariable final String productId,
                                                                @PathVariable final PriceEnums.Level level,
                                                                @PathVariable final String nodeId,
                                                                @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {
        if (!priceService.isValidNodeId(nodeId, level, Constant.WHOLESALE_PRICE)) {
            return new ResponseEntity(new MessageResponse("NodeID " + nodeId + " is not a wholesale price list"), HttpStatus.BAD_REQUEST);
        }
        DateUtility.validateDateRangeForPriceLevel(startDate, endDate, level);
        return new ResponseEntity<>(wholesalePriceService.getWholesalePrice(productId, level, nodeId, startDate, endDate), HttpStatus.OK);
    }

    @Operation(summary = "Returns wholesalePrice with level and nodeId as input")
    @RequestMapping(value = "/v1/wholesalePrice/{level}/{nodeId}", method = RequestMethod.POST, consumes = {"application/json"}, produces = "application/json")
    public ResponseEntity<List<Price>> getWholesalePriceByProductIdsAndNodeId(@PathVariable final PriceEnums.Level level,
                                                                              @PathVariable final String nodeId,
                                                                              @RequestBody final ProductIds productIds,
                                                                              @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                              @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {
        validateSearchRequest(productIds);
        if (!priceService.isValidNodeId(nodeId, level, Constant.WHOLESALE_PRICE)) {
            return new ResponseEntity(new MessageResponse("NodeID " + nodeId + " is not a valid wholesale node ID"), HttpStatus.BAD_REQUEST);
        }

        if (productIds.getProductIds().size() > getPostArticleRequestLimit()) {
            return new ResponseEntity(new MessageResponse("Number of products in the request exceeds " + getPostArticleRequestLimit()), HttpStatus.BAD_REQUEST);
        }

        DateUtility.validateDateRangeForPriceLevel(startDate, endDate, level);

        return new ResponseEntity<>(wholesalePriceService.getWholesalePrices(productIds.getProductIds(), level, nodeId, startDate, endDate), HttpStatus.OK);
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
}

