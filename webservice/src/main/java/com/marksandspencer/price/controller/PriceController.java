package com.marksandspencer.price.controller;

import com.marksandspencer.price.Utility.DateUtility;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.domain.PriceList;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.service.PriceService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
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

import javax.validation.Valid;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json", "application/xml"})
public class PriceController {

    private static final String INVALID_FORMAT = "invalid Date Format";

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
    public ResponseEntity getPricesByProductIdsAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final String priceHierarchy,
                                                                                       @Valid @RequestBody final ProductIds productIds,
                                                                                       @RequestParam(value = "startDate", required = false) final String startDate,
                                                                                       @RequestParam(value = "endDate", required = false) final String endDate) {
        String validateMsg = DateUtility.isDateValidFormat(startDate, endDate);
        if (!validateMsg.isEmpty()) {
            final MessageResponse msg = new MessageResponse();
            msg.setMessage(validateMsg +  INVALID_FORMAT);
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<> ((priceService.getPricesByProductIdsAndStartDateAndEndateAndPriceHierarchy(productIds.getProductIds(), priceHierarchy, startDate, endDate)), HttpStatus.OK);
    }

    @RequestMapping(value = "/v1/retailPrice/{productId}/{priceHierarchy}", method = RequestMethod.GET)
    public ResponseEntity getPriceByProductIdAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final String productId,
                                                                                     @PathVariable final String priceHierarchy,
                                                                                     @RequestParam(value = "startDate", required = false) final String startDate,
                                                                                     @RequestParam(value = "endDate", required = false) final String endDate) {
        String validateMsg = DateUtility.isDateValidFormat(startDate, endDate);
        if (!validateMsg.isEmpty()) {
            final MessageResponse msg = new MessageResponse();
            msg.setMessage(validateMsg +  INVALID_FORMAT);
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
	    return new ResponseEntity<> (priceService.getPriceByProductIdAndStartDateAndEndateAndPriceHierarchy(productId, priceHierarchy, startDate, endDate), HttpStatus.OK);
    }

    @ExceptionHandler(NoPriceFoundException.class)
    public ResponseEntity<MessageResponse> noPriceFoundExceptionHandler(final NoPriceFoundException ex) {
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
    }
}
