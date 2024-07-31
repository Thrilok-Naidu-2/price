package com.marksandspencer.extractor.exception;

public class PriceRuntimeExtractorException extends RuntimeException {

    public PriceRuntimeExtractorException() {

    }

    public PriceRuntimeExtractorException(final String message) {
        super(message);
    }

    public PriceRuntimeExtractorException(String message, Exception e) {
        super(message, e);
    }
}