package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.exception.InvalidSalesOrgException;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.UUID;

public abstract class AbstractExtractController {

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    protected final DataExtractService dataExtractService;

    protected final ResponseBuilder responseBuilder;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String BP_SALES_ORG = "6000";

    protected AbstractExtractController(
            DataExtractService dataExtractService,
            ResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }

    protected ResponseEntity<DataExtractResponse> getDataExtract(String salesOrg, String priceList)  {

        /**
         * Commenting out validation of SalesOrg.
         * Chunker has now been implemented on Price service extract.
         * Remove this code in next iteration.
         **/

        // validateSalesOrg(salesOrg);

        DataExtractStatus dataExtractStatus = dataExtractService.extractDataBySalesOrg(salesOrg, priceList);

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(Throwable throwable) {
        UUID uuid = UUID.randomUUID();

        logger.error("Caught by generic exception handler. Reference: " + uuid, throwable);

        DataExtractResponse dataExtractResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE_HEAD + uuid);

        return new ResponseEntity<>(dataExtractResponse, HttpStatus.INTERNAL_SERVER_ERROR);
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
