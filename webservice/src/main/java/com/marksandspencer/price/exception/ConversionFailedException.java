package com.marksandspencer.price.exception;

public class ConversionFailedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ConversionFailedException(final String message) {
        super(message);
    }
}
