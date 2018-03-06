package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public abstract class AbstractExtractController {

    protected final DataExtractService dataExtractService;

    protected final ResponseBuilder responseBuilder;

    protected AbstractExtractController(
            DataExtractService dataExtractService,
            ResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }

    protected ResponseEntity<DataExtractResponse> getDataExtract(String salesOrg, String priceList)  {

        DataExtractStatus dataExtractStatus = dataExtractService.extractDataBySalesOrg(salesOrg, priceList);

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }

}
