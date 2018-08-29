package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.HttpStatus;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import java.util.UUID;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping(value = "/api/prices/v1")
public class WholesalePriceExtractController  extends AbstractExtractController {

    public static final String BAD_REQUEST_ERROR_MESSAGE = "Bad Request. Reference: ";

    private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
	public WholesalePriceExtractController(
			@Qualifier("wholesalePriceExtractDataExtractService") DataExtractService dataExtractService,
			@Qualifier("wholesalePriceResponseBuilder") ResponseBuilder responseBuilder) {
		super(dataExtractService, responseBuilder);
	}

	@RequestMapping(value = "dataextract/wholesalepricelist", method = RequestMethod.GET)
	public ResponseEntity<DataExtractResponse> getDataExtractForWholesalePriceBySalesOrgPriceList(@RequestParam(value = "salesOrg") String salesOrg, @RequestParam(value = "priceList") String priceList) {
		return super.getDataExtract(salesOrg, priceList);
	}

   @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<DataExtractResponse> requiredParamExceptionHandler(final MissingServletRequestParameterException exception) {
        final UUID uuid = UUID.randomUUID();
        logger.error("Caught by missing request parameter exception handler. Reference: " + uuid, exception);
        final DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(BAD_REQUEST_ERROR_MESSAGE + uuid);
        return new ResponseEntity<>(dataExtractResponse, HttpStatus.BAD_REQUEST);
    }

}
