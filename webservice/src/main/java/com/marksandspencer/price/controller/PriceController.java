package com.marksandspencer.price.controller;

import com.marksandspencer.price.configuration.PriceHistoryConfig;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceList;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.DateUtility;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;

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

import java.time.LocalDate;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json"})
public class PriceController {

	private final PriceService priceService;

	private final PriceHistoryConfig priceHistoryConfig;

	public PriceController(PriceService priceService, PriceHistoryConfig priceHistoryConfig) {
		this.priceService = priceService;
		this.priceHistoryConfig = priceHistoryConfig;
	}

	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET, produces = {"application/json"})
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")
						})
	public ResponseEntity<PriceList> getAllPrices(final Pageable pageable) {
		return new ResponseEntity(new PriceList((PageImpl<PriceListing>) priceService.getPricesListings(pageable)),  HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/{productId}", method = RequestMethod.GET)
	public ResponseEntity<Price> getPriceByProductId(@PathVariable final String productId) {
		return new ResponseEntity<>(priceService.getPrice(productId), HttpStatus.OK);
	}

    @RequestMapping(value = "/v1/retailPrice/{level}/{nodeId}", method = RequestMethod.POST, consumes = {"application/json"})
    public ResponseEntity getPricesByProductIdsAndStartDateAndEndDateAndPriceHierarchy(@PathVariable  final PriceEnums.Level level,
																					   @PathVariable final String nodeId,
                                                                                       @RequestBody final ProductIds productIds,
                                                                                       @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                                       @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {
        DateUtility.validateDateRangeForPriceLevel(startDate, endDate, level);
		if (startDate  != null && endDate != null && DateUtility.validateDateAsHistory(endDate, priceHistoryConfig.getMonths(), priceHistoryConfig.getYears())) {
			return new ResponseEntity<>(priceService.getPriceHistories(productIds, level, nodeId, startDate, endDate), HttpStatus.OK);
		}
        return new ResponseEntity<>(priceService.getPrices(productIds.getProductIds(), level, nodeId, startDate, endDate), HttpStatus.OK);
    }

    @RequestMapping(value = "/v1/retailPrice/{productId}/{level}/{nodeId}", method = RequestMethod.GET)
    public ResponseEntity getPriceByProductIdAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final String productId,
                                                                                     @PathVariable final PriceEnums.Level level,
                                                                                     @PathVariable final String nodeId,
                                                                                     @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                                     @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {
		DateUtility.validateDateRangeForPriceLevel(startDate, endDate, level);
		if (startDate  != null && endDate != null && DateUtility.validateDateAsHistory(endDate, priceHistoryConfig.getMonths(), priceHistoryConfig.getYears())) {
			return new ResponseEntity<>(priceService.getPriceHistory(productId, level, nodeId, startDate, endDate), HttpStatus.OK);
		}
       	return new ResponseEntity<>(priceService.getPrice(productId, level, nodeId, startDate, endDate), HttpStatus.OK);
    }
}
