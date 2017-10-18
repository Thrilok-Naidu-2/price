package com.marksandspencer.price.controller;

import com.marksandspencer.price.configuration.PriceHistoryConfig;
import com.marksandspencer.price.configuration.SecurityConfig;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceList;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.DateUtility;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.apache.commons.codec.binary.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json"})
public class PriceController {

    private final PriceService priceService;

	private static final Logger LOGGER = Logger.getLogger( PriceController.class.getName() );

	@Autowired
	private SecurityConfig securityConfig;

	@Autowired
	private PriceHistoryConfig priceHistoryConfig;

	static final String PATH = ":80/api/priceHistories/v1/retailPrice/";

	PriceController(final PriceService priceService) {
		this.priceService = priceService;
	}

	HttpHeaders createHeaders() {
		return new HttpHeaders() {
			{
				String auth = securityConfig.getUser().getName() + ":" + securityConfig.getUser().getPassword();
				byte[] encodedAuth = Base64.encodeBase64(
						auth.getBytes(Charset.forName("US-ASCII")));
				String authHeader = "Basic " + new String(encodedAuth);
				set("Authorization", authHeader);
			}
		};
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

    @RequestMapping(value = "/v1/retailPrice/{priceHierarchy}", method = RequestMethod.POST, consumes = {"application/json", "application/xml"})
    public ResponseEntity getPricesByProductIdsAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final PriceHierarchy.HierarchyType priceHierarchy,
                                                                                       @RequestBody final ProductIds productIds,
                                                                                       @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                                       @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {
        DateUtility.validateDateRange(startDate, endDate);
        return new ResponseEntity<>((priceService.getPrices(productIds.getProductIds(), priceHierarchy, startDate, endDate)), HttpStatus.OK);
    }

    @RequestMapping(value = "/v1/retailPrice/{productId}/{priceHierarchy}", method = RequestMethod.GET)
    public ResponseEntity getPriceByProductIdAndStartDateAndEndDateAndPriceHierarchy(@PathVariable final String productId,
                                                                                     @PathVariable final PriceHierarchy.HierarchyType priceHierarchy,
                                                                                     @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                                     @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {
		DateUtility.validateDateRange(startDate, endDate);
		if (endDate != null && DateUtility.validateDateAsHistory(endDate)) {
			LOGGER.log(Level.INFO, "In Price History, endate : " + endDate.toString());
			return new ResponseEntity<>(getPriceHistory(productId, priceHierarchy, startDate, endDate), HttpStatus.OK);
		}

	    return new ResponseEntity<>(priceService.getPrice(productId, priceHierarchy, startDate, endDate), HttpStatus.OK);
    }

	private String getPriceHistory(String productId, PriceHierarchy.HierarchyType priceHierarchy, LocalDate startDate, LocalDate endDate) {
		final UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(priceHistoryConfig.getEndpoint() + PATH + productId + "/" + priceHierarchy);
		builder.queryParam("startDate", startDate);
		builder.queryParam("endDate", endDate);
		final RestTemplate restTemplate = new RestTemplate();
		final HttpEntity<?> requestEntity = new HttpEntity<>(createHeaders());
		LOGGER.log(Level.INFO, "Price History URI : " + builder.toUriString());
		return restTemplate.exchange(builder.toUriString(), HttpMethod.GET, requestEntity, new ParameterizedTypeReference<String>() {}).getBody();
	}
}
