package com.marksandspencer.price.exception;


public class NoInterfaceTypeFoundException extends RuntimeException  {

    private static final long serialVersionUID = 1L;

    public NoInterfaceTypeFoundException(final String message) {
        super(message);
    }
}
