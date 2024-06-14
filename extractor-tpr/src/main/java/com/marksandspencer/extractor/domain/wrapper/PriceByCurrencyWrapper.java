package com.marksandspencer.extractor.domain.wrapper;

import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;

public class PriceByCurrencyWrapper {

    private boolean isPriceInfoSegmentUpdated;

    private PriceByCurrency priceByCurrency;

    public PriceByCurrencyWrapper(boolean isPriceInfoSegmentUpdated, PriceByCurrency priceByCurrency) {
        this.isPriceInfoSegmentUpdated = isPriceInfoSegmentUpdated;
        this.priceByCurrency = priceByCurrency;
    }

    public boolean isPriceInfoSegmentUpdated() {
        return isPriceInfoSegmentUpdated;
    }

    public void setPriceInfoSegmentUpdated(boolean priceInfoSegmentUpdated) {
        isPriceInfoSegmentUpdated = priceInfoSegmentUpdated;
    }

    public PriceByCurrency getPriceByCurrency() {
        return priceByCurrency;
    }

    public void setPriceByCurrency(PriceByCurrency priceByCurrency) {
        this.priceByCurrency = priceByCurrency;
    }
}
