package com.marksandspencer.price.domain;

public class PriceForm {

    private String priceId;

    private String priceDescription;

    private String priceType;

    public String getPriceId() {
        return priceId;
    }

    public void setPriceId(final String priceId) {
        this.priceId = priceId;
    }

    public String getPriceDescription() {
        return priceDescription;
    }

    public void setPriceDescription(final String priceDescription) {
        this.priceDescription = priceDescription;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(final String priceType) {
        this.priceType = priceType;
    }
}
