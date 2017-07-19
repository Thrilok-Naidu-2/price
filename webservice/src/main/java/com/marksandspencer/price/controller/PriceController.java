package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.exception.DateFormatException;
import com.marksandspencer.price.utility.DateUtility;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.domain.PriceList;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.service.PriceService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.stream.Stream;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json"})
public class PriceController {

    private final PriceService priceService;

	PriceController(final PriceService priceService) {
		this.priceService = priceService;
	}

	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET, produces = "application/json")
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
		return new ResponseEntity<>(priceService.getPriceByProductId(productId), HttpStatus.OK);
	}

    @RequestMapping(value = "/v1/retailPrice/{priceHierarchy}", method = RequestMethod.POST, consumes = {"application/json", "application/xml"})
    public ResponseEntity getPricesByProductIdsAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final PriceHierarchy.HierarchyType priceHierarchy,
                                                                                       @RequestBody final ProductIds productIds,
                                                                                       @RequestParam(value = "startDate", required = false) final String startDate,
                                                                                       @RequestParam(value = "endDate", required = false) final String endDate) {
        validateDateRange(startDate, endDate);
        return new ResponseEntity<>((priceService.getPricesByProductIdsAndHierarchyTypeAndValidityDates(productIds.getProductIds(), priceHierarchy, startDate, endDate)), HttpStatus.OK);
    }

    @RequestMapping(value = "/v1/retailPrice/{productId}/{priceHierarchy}", method = RequestMethod.GET)
    public ResponseEntity getPriceByProductIdAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final String productId,
                                                                                     @PathVariable final PriceHierarchy.HierarchyType priceHierarchy,
                                                                                     @RequestParam(value = "startDate", required = false) final String startDate,
                                                                                     @RequestParam(value = "endDate", required = false) final String endDate) {
	    validateDateRange(startDate, endDate);
	    return new ResponseEntity<>(priceService.getPriceByProductIdAndHierarchyTypeAndValidityDates(productId, priceHierarchy, startDate, endDate), HttpStatus.OK);
    }

    private void validateDateRange(final String startDate, final String endDate) {
	    if (!stringsContainEmptyString(startDate, endDate)) {
            validateDate(startDate);
            validateDate(endDate);
            validateDateIsBeforeDate(startDate, endDate);
        }
    }

    private void validateDate(final String date) {
	    if (date != null & StringUtils.isNotEmpty(date)) {
            if (!DateUtility.isDateValidFormat(date)) {
                throw new DateFormatException("Date " + date + " is in invalid format");
            }
        }
    }

    private void validateDateIsBeforeDate(final String startDate, final String endDate) {
        if (!DateUtility.dateIsAfterOrEqualsGivenDate(endDate, startDate)) {
            throw new IllegalArgumentException("Start date of " + startDate + " must be after end date of " + endDate);
        }
    }

    private boolean stringsContainEmptyString(final String... strings) {
        return Stream.of(strings).anyMatch(string -> string == null || string.isEmpty());
    }

    @ExceptionHandler(DateFormatException.class)
    public ResponseEntity<MessageResponse> dateFormatExceptionhandler(final DateFormatException ex) {
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoPriceFoundException.class)
    public ResponseEntity<MessageResponse> noPriceFoundExceptionHandler(final NoPriceFoundException ex) {
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<MessageResponse> illegalArgumentExceptionHandler(final IllegalArgumentException ex) {
	    return new ResponseEntity<MessageResponse>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }
}
