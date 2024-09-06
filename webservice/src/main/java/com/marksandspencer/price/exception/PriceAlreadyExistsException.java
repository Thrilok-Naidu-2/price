package com.marksandspencer.price.exception;

public class PriceAlreadyExistsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PriceAlreadyExistsException(final String message) {
        super(message);
    }
}
