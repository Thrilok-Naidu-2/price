package com.marksandspencer.price.exception;

public class NoPriceFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoPriceFoundException(final String message) {
        super(message);
    }
}
