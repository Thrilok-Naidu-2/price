package com.marksandspencer.extractor.exception;

public class TprPriceHandlerException extends  RuntimeException {

    private static final long serialVersionUID = 1L;

    public TprPriceHandlerException(final String message) {
        super(message);
    }

    public TprPriceHandlerException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
