package com.marksandspencer.dataextract.exception;

public class InvalidSalesOrgException extends RuntimeException {
    public InvalidSalesOrgException(final String salesOrg) {
        super ("The sales Organisation - " + salesOrg + " is not currently supported");
    }
}
