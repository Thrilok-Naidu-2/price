package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.exception.InvalidSalesOrgException;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public abstract class AbstractExtractController {

    protected final DataExtractService dataExtractService;

    protected final ResponseBuilder responseBuilder;

    private static final String BP_SALES_ORG = "6000";

    protected AbstractExtractController(
            DataExtractService dataExtractService,
            ResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }

    protected ResponseEntity<DataExtractResponse> getDataExtract(String salesOrg, String priceList)  {
        validateSalesOrg(salesOrg);

        DataExtractStatus dataExtractStatus = dataExtractService.extractDataBySalesOrg(salesOrg, priceList);

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }

    private void validateSalesOrg(String salesOrg) {
        if (!validSalesOrg(salesOrg)) {
            throw new InvalidSalesOrgException(salesOrg);
        }
    }

    private boolean validSalesOrg(String salesOrg) {
        //TODO - currently restricting to BP due to performance issues. Dataextract to be converted to chunked extractor and this validation will then be removed
        return salesOrg.equals(BP_SALES_ORG) ? true : false;
    }

}
