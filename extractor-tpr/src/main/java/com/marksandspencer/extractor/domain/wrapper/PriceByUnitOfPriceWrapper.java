package com.marksandspencer.extractor.domain.wrapper;

import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;

public class PriceByUnitOfPriceWrapper {

    private boolean isPriceInfoSegmentUpdated;

    private PriceByUnitOfPrice priceByUnitOfPrice;

    public PriceByUnitOfPriceWrapper(boolean isPriceInfoSegmentUpdated, PriceByUnitOfPrice priceByUnitOfPrice) {
        this.isPriceInfoSegmentUpdated = isPriceInfoSegmentUpdated;
        this.priceByUnitOfPrice = priceByUnitOfPrice;
    }

    public boolean isPriceInfoSegmentUpdated() {
        return isPriceInfoSegmentUpdated;
    }

    public void setPriceInfoSegmentUpdated(boolean priceInfoSegmentUpdated) {
        isPriceInfoSegmentUpdated = priceInfoSegmentUpdated;
    }

    public PriceByUnitOfPrice getPriceByUnitOfPrice() {
        return priceByUnitOfPrice;
    }

    public void setPriceByUnitOfPrice(PriceByUnitOfPrice priceByUnitOfPrice) {
        this.priceByUnitOfPrice = priceByUnitOfPrice;
    }
}
