package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.domain.wrappers.request.LabelTypeWrapper;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.service.AdminPriceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping(value = "/api/prices", produces = {"application/json"})
public class AdminPriceController {

	private final AdminPriceService adminPriceService;

	AdminPriceController(final AdminPriceService adminPriceService) {
		this.adminPriceService = adminPriceService;
	}

	@RequestMapping(value = "/v1/admin/{productId}", method = RequestMethod.GET)
	public ResponseEntity<AdminPrice> getAdminPriceByProductId(@PathVariable final String productId) {
		return new ResponseEntity<>(adminPriceService.getAdminPriceByProductId(productId), HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/admin/labelType/{productId}", method = RequestMethod.POST)
	public ResponseEntity<MessageResponse> updateLabelType(@PathVariable final String productId, @Valid @RequestBody final LabelTypeWrapper labelType) {
		return new ResponseEntity<MessageResponse>(adminPriceService.updateLabelType(productId, labelType.getLabelType()), HttpStatus.OK);
	}

    @ExceptionHandler(NoPriceFoundException.class)
    public ResponseEntity<MessageResponse> noPriceFoundExceptionHandler(final NoPriceFoundException ex) {
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
    }

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<MessageResponse> illegalArgumentExceptionHandler(final IllegalArgumentException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}

}
