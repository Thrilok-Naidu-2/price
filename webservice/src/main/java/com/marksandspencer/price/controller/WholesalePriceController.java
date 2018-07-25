package com.marksandspencer.price.controller;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.WholesalePriceService;
import com.marksandspencer.price.utility.DateUtility;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import java.time.LocalDate;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json"})
public class WholesalePriceController {

    private final WholesalePriceService wholesalePriceService;

    private final PriceService priceService;

    public WholesalePriceController(WholesalePriceService wholesalePriceService, PriceService priceService) {
        this.wholesalePriceService = wholesalePriceService;
        this.priceService = priceService;
    }

    @RequestMapping(value = "/v1/wholesalePrice/{productId}/{level}/{nodeId}", method = RequestMethod.GET)
    public ResponseEntity getWholesalePriceByProductIdAndNodeId(@PathVariable final String productId,
                                                                @PathVariable final PriceEnums.Level level,
                                                                @PathVariable final String nodeId,
                                                                @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate startDate,
                                                                @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate endDate) {
        if (!priceService.isValidNodeId(nodeId, level, Constant.WHOLESALE_PRICE)) {
            return new ResponseEntity<>(new MessageResponse("NodeID " + nodeId + " is not a wholesale price list"), HttpStatus.BAD_REQUEST);
        }
        DateUtility.validateDateRangeForPriceLevel(startDate, endDate, level);
        return new ResponseEntity<>(wholesalePriceService.getWholesalePrice(productId, level, nodeId, startDate, endDate), HttpStatus.OK);
    }
}
