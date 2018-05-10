package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PriceByCurrencyFactory {

	public static String CURRENCY_DEFAULT = "GBP";

	public static PriceByCurrency buildPriceByCurrency(final String currency, final List<PriceInfo> priceInfoList) {
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(currency);
		List<PriceInfo> vkp0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)).collect(Collectors.toList());
		List<PriceInfo> vka0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKA0)).collect(Collectors.toList());
		priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
		priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
		mergedPriceInfoList.addAll(vkp0PriceInfoList);
		mergedPriceInfoList.addAll(vka0PriceInfoList);
		priceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);
		return priceByCurrency;
	}

	public static PriceByCurrency buildPriceByCurrency(final String currency, final PriceInfo... priceInfos) {
		return buildPriceByCurrency(currency, Arrays.asList(priceInfos));
	}

	public static PriceByCurrency buildPriceByCurrency(final PriceInfo... priceInfos) {
		return buildPriceByCurrency(CURRENCY_DEFAULT, priceInfos);
	}

	public static PriceByCurrency buildPriceByCurrencyWithoutMergedPriceInfoList(final String currency, final List<PriceInfo> priceInfoList) {
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(currency);
		List<PriceInfo> vkp0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)).collect(Collectors.toList());
		List<PriceInfo> vka0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKA0)).collect(Collectors.toList());
		priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
		priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
		return priceByCurrency;
	}

	public static PriceByCurrency buildPriceByCurrencyWithoutMergedPriceInfoList(final PriceInfo... priceInfos) {
		return buildPriceByCurrencyWithoutMergedPriceInfoList(CURRENCY_DEFAULT, Arrays.asList(priceInfos));
	}

}
