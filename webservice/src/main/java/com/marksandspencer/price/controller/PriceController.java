package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.Price;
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
import org.springframework.web.bind.annotation.ExceptionHandler;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json", "application/xml"})
public class PriceController {

	private final PriceService priceService;

	PriceController(final PriceService priceService) {
		this.priceService = priceService;
	}

    /**
     * Get Price Listing.
     * @return {@link PriceListing}
     */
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

    /**
     * Get Price based on priceId.
     * @param priceId is id of price.
     * @return {@link Price}
     */
	@RequestMapping(value = "/v1/{priceId}", method = RequestMethod.GET)
	public ResponseEntity<Price> getPriceByPriceId(@PathVariable final String priceId) {
		return new ResponseEntity<>(priceService.getPriceByPriceId(priceId), HttpStatus.OK);
	}

    @ExceptionHandler(NoPriceFoundException.class)
    public ResponseEntity<MessageResponse> noPriceFoundExceptionHandler(final NoPriceFoundException ex) {
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
    }

}
