package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/prices/v1")
public class ParallelPriceListController {

    private final ParallelDataextractService parallelDataextractService;

    private final ResponseBuilder responseBuilder;

    public ParallelPriceListController(
            @Qualifier("parallelDataextractService") final ParallelDataextractService parallelDataextractService,
            @Qualifier("parallelExtractResponseBuilder") final ResponseBuilder responseBuilder) {
        this.parallelDataextractService = parallelDataextractService;
        this.responseBuilder = responseBuilder;
    }

    @RequestMapping(value = "dataextract/pricelist", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtractForAzure(@RequestParam(value = "priceListId") final String priceListId) {

        final DataExtractStatus dataExtractStatus = parallelDataextractService.extractData(priceListId);
        final DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        return new ResponseEntity<>(response, statusCode);
    }
}
