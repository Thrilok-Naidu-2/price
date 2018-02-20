package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/prices/v1")
public class PriceListExtractController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected final DataExtractService dataExtractService;

    protected final ResponseBuilder responseBuilder;

    @Autowired
    public PriceListExtractController(
            DataExtractService dataExtractService,
            ResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }


    @RequestMapping(value = "dataextract/pricelist/{salesOrg}/{priceList}", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtractForSalesOrgPriceList(@PathVariable String salesOrg, @PathVariable String priceList)  {

        DataExtractStatus dataExtractStatus = dataExtractService.extractDataBySalesOrg(salesOrg, priceList);

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }

}

