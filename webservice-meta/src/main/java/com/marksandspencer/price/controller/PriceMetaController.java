package com.marksandspencer.price.controller;


import com.marksandspencer.price.domain.DataIntegrityResult;
import com.marksandspencer.price.domain.response.PriceCountResponse;
import com.marksandspencer.price.service.PriceMetaService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(value = "/api/meta", produces = {APPLICATION_JSON_VALUE})
public class PriceMetaController {

    private final PriceMetaService priceMetaService;

    public PriceMetaController(final PriceMetaService priceMetaService) {
        this.priceMetaService = priceMetaService;
    }


    @RequestMapping(value = "/v1/iDoc/count", method = RequestMethod.GET, produces = {APPLICATION_JSON_VALUE})
    public ResponseEntity<PriceCountResponse> getPriceCount(@RequestParam(value = "interfaceType") String interfaceType) {
        return new ResponseEntity(priceMetaService.getPriceCount(interfaceType), HttpStatus.OK);
    }

    @ApiImplicitParams( {
            @ApiImplicitParam(name = "startTime", dataType = "date", paramType = "query",
                    value = "Date format is expected dd-mm-yyyy"),
            @ApiImplicitParam(name = "endTime", dataType = "date", paramType = "query",
                    value = "Date format is expected dd-mm-yyyy")})
    @RequestMapping(value = "/v1/data/integrity", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<DataIntegrityResult> getPriceDataListForDateRange(
            @RequestParam(required = true, value = "startTime", defaultValue = "") final String startTime,
            @RequestParam(required = true, value = "endTime", defaultValue = "") final String endTime) {
        DataIntegrityResult result = null;
        result = priceMetaService.getPriceDataForDateRange(startTime, endTime);
        return new ResponseEntity(result, HttpStatus.OK);
    }

}
