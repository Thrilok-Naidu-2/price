package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;
import java.util.List;

public class PriceByCurrencyFactory {

    public static String CURRENCY_DEFAULT = "GBP";

    public static PriceByCurrency buildPriceByCurrency(final String currency, final List<PriceInfo> priceInfoList) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        priceByCurrency.setPriceInfoList(priceInfoList);
        return priceByCurrency;
    }

    public static PriceByCurrency buildPriceByCurrency(final String currency, final PriceInfo... priceInfos) {
        return buildPriceByCurrency(currency, Arrays.asList(priceInfos));
    }

    public static PriceByCurrency buildPriceByCurrency(final PriceInfo... priceInfos) {
        return buildPriceByCurrency(CURRENCY_DEFAULT, priceInfos);
    }

}
