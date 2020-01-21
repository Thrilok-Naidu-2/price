package com.marksandspencer.extractor.exception;

public class PriceHandlerException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PriceHandlerException(final String message) {
        super(message);
    }

    public PriceHandlerException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
