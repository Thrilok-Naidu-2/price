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

@RestController
@RequestMapping(value = "/api/prices/v1")
public class RetailPriceExtractController extends AbstractExtractController {

	@Autowired
	public RetailPriceExtractController(
			@Qualifier("retailPriceExtractDataExtractService") DataExtractService dataExtractService,
			@Qualifier("retailPriceResponseBuilder") ResponseBuilder responseBuilder) {
		super(dataExtractService, responseBuilder);
	}

	@RequestMapping(value = "dataextract/retailpricelist", method = RequestMethod.GET)
	public ResponseEntity<DataExtractResponse> getDataExtractForRetailPriceBySalesOrgPriceList(@RequestParam(value = "salesOrg") String salesOrg, @RequestParam(value = "priceList") String priceList) {
		return super.getDataExtract(salesOrg, priceList);
	}

}
