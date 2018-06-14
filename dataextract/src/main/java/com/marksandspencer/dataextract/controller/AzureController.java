package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.AzureService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/prices/v1")
public class AzureController {

    private final AzureService azureService;

    private final ResponseBuilder responseBuilder;

    public AzureController(
            @Qualifier("azureExtractDataExtractService") AzureService azureService,
            @Qualifier("azureResponseBuilder") ResponseBuilder responseBuilder) {
        this.azureService = azureService;
        this.responseBuilder = responseBuilder;
    }

    @RequestMapping(value = "dataextract/azure", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtractForAzure(@RequestParam(value = "salesOrg") String salesOrg, @RequestParam(value = "priceList") String priceList) {

        DataExtractStatus dataExtractStatus = azureService.callAzureCli(salesOrg, priceList);

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }
}
