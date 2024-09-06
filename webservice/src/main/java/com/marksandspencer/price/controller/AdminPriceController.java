package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.domain.wrappers.request.LabelTypeWrapper;
import com.marksandspencer.price.service.AdminPriceService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json"})
public class AdminPriceController {

    private final AdminPriceService adminPriceService;

    AdminPriceController(final AdminPriceService adminPriceService) {
        this.adminPriceService = adminPriceService;
    }

    @Operation(summary = "This endpoint returns to adminPrice of given productID")
    @RequestMapping(value = "/v1/admin/{productId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<AdminPrice> getAdminPriceByProductId(@PathVariable final String productId) {
        return new ResponseEntity<>(adminPriceService.getAdminPriceByProductId(productId), HttpStatus.OK);
    }

    @Operation(summary = "This endpoint allows to update Label type of item with given productID")
    @RequestMapping(value = "/v1/admin/labelType/{productId}", method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<MessageResponse> updateLabelType(@PathVariable final String productId, @Valid @RequestBody final LabelTypeWrapper labelType) {
        return new ResponseEntity<MessageResponse>(adminPriceService.updateLabelType(productId, labelType.getLabelType()), HttpStatus.OK);
    }

}
