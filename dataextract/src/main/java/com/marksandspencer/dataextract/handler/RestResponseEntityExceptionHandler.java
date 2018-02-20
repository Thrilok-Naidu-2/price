package com.marksandspencer.dataextract.handler;


import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.exception.InvalidSalesOrgException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String COLON = "  :  ";

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleException(final Exception ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), HttpStatus.INTERNAL_SERVER_ERROR);
	}


	@ExceptionHandler(InvalidSalesOrgException.class)
	public ResponseEntity<ErrorResponse> invalidSalesOrgExceptionHandler(final InvalidSalesOrgException ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new ErrorResponse(ex.getMessage()  + COLON + errorRef), HttpStatus.NOT_FOUND);
	}

	private String logError(Exception ex) {
		String errorRef = "Error Reference: " + UUID.randomUUID();
		logger.error(errorRef, ex);
		return errorRef;
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
															 HttpHeaders headers, HttpStatus status, WebRequest request) {
		if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
			request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
		}
		String errorRef = logError(ex);
		return new ResponseEntity<Object>(new ErrorResponse(status.getReasonPhrase() + COLON + errorRef), headers, status);
	}

}

