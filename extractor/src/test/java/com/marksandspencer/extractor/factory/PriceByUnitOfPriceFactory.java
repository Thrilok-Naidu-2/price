package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;

public class PriceByUnitOfPriceFactory {

    public static PriceByUnitOfPrice buildPriceByUnitOfPrice(final String unitOfPrice, final boolean isActive, final PriceInfo... priceInfos) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(unitOfPrice);
        priceByUnitOfPrice.setActive(isActive);
        priceByUnitOfPrice.setPriceInfoList(Arrays.asList(priceInfos));

        return priceByUnitOfPrice;
    }

}
