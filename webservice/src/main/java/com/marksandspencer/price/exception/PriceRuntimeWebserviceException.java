package com.marksandspencer.price.exception;

public class PriceRuntimeWebserviceException extends RuntimeException {

    public PriceRuntimeWebserviceException() {

    }

    public PriceRuntimeWebserviceException(final String message) {
        super(message);
    }

    public PriceRuntimeWebserviceException(String message, Exception e) {
        super(message, e);
    }
}