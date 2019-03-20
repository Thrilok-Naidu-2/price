package com.marksandspencer.extractor.exception;

public class KafkaReadException extends RuntimeException {

    private String errorCode;

    public KafkaReadException(){

    }
    public KafkaReadException( final String message,final Throwable cause, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

}
