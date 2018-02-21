package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/prices/v1")
public class PriceListExtractController extends AbstractExtractController {

    @Autowired
    public PriceListExtractController(
            @Qualifier("priceDataExtractService") DataExtractService dataExtractService,
            @Qualifier("priceResponseBuilder") ResponseBuilder responseBuilder) {
        super(dataExtractService, responseBuilder);
    }


    @RequestMapping(value = "dataextract/price/{salesOrg}/{priceList}", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getPriceDataExtractForSalesOrgPriceList(@PathVariable String salesOrg, @PathVariable String priceList)  {

        DataExtractStatus dataExtractStatus = dataExtractService.extractDataBySalesOrg(salesOrg, priceList, "RETAIL");

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }

    @RequestMapping(value = "dataextract/wholesaleprice/{salesOrg}/{priceList}", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getWholesalePriceDataExtractForSalesOrgPriceList(@PathVariable String salesOrg, @PathVariable String priceList)  {

        DataExtractStatus dataExtractStatus = dataExtractService.extractDataBySalesOrg(salesOrg, priceList, "WHOLESALE");

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }
}

