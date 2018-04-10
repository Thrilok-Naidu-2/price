package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;

public class PriceByUnitOfPriceFactory {

    public static PriceByUnitOfPrice buildPriceByUnitOfPrice(final PriceEnums.UnitOfPrice unitOfPrice, final boolean active, final PriceInfo... priceInfos) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(unitOfPrice);
        priceByUnitOfPrice.setActive(active);
        priceByUnitOfPrice.setPriceInfoList(Arrays.asList(priceInfos));

        return priceByUnitOfPrice;
    }

}
