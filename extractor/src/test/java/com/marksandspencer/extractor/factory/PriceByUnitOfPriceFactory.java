package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;

import java.util.Arrays;
import java.util.List;

public class PriceByUnitOfPriceFactory {

    public static PriceByUnitOfPrice buildPriceByUnitOfPrice(final PriceEnums.UnitOfPrice unitOfPrice, final boolean active, final PriceByCurrency... pricesByCurrency) {
        return buildPriceByUnitOfPrice(unitOfPrice, active, Arrays.asList(pricesByCurrency));
    }

    public static PriceByUnitOfPrice buildPriceByUnitOfPrice(final PriceEnums.UnitOfPrice unitOfPrice, final boolean active, final List<PriceByCurrency> priceByCurrencyList) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(unitOfPrice);
        priceByUnitOfPrice.setActive(active);
        priceByUnitOfPrice.setPriceByCurrencyList(priceByCurrencyList);

        return priceByUnitOfPrice;
    }
}
