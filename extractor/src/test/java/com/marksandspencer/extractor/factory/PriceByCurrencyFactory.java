package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PriceByCurrencyFactory {

	public static String CURRENCY_DEFAULT = "GBP";

	public static PriceByCurrency buildPriceByCurrency(final String currency, final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList) {
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(currency);
		priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
		priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
		priceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);
		return priceByCurrency;
	}

	public static PriceByCurrency buildPriceByCurrency(final String currency, final List<PriceInfo> vkp0PriceInfoList) {
		return buildPriceByCurrency(currency, vkp0PriceInfoList, Collections.emptyList(), vkp0PriceInfoList);
	}

	public static PriceByCurrency buildPriceByCurrency(final String currency, final PriceInfo... priceInfos) {
		return buildPriceByCurrency(currency, Arrays.asList(priceInfos));
	}

	public static PriceByCurrency buildPriceByCurrency(final PriceInfo... priceInfos) {
		return buildPriceByCurrency(CURRENCY_DEFAULT, priceInfos);
	}

	public static PriceByCurrency buildPriceByCurrency(final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList) {
		return buildPriceByCurrency(CURRENCY_DEFAULT, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
	}

	public static PriceByCurrency buildPriceByCurrencyWithoutMergedPriceInfoList(final String currency, final List<PriceInfo> vkp0PriceInfoList) {
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(currency);
		priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
		priceByCurrency.setVka0PriceInfoList(Collections.emptyList());
		return priceByCurrency;
	}

	public static PriceByCurrency buildPriceByCurrencyWithoutMergedPriceInfoList(final PriceInfo... vkp0PriceInfoList) {
		return buildPriceByCurrencyWithoutMergedPriceInfoList(CURRENCY_DEFAULT, Arrays.asList(vkp0PriceInfoList));
	}

}
