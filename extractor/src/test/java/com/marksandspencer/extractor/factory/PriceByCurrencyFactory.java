package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class PriceByCurrencyFactory {

    public static String CURRENCY_DEFAULT = "GBP";

    public static PriceByCurrency buildPriceByCurrency(final String currency, final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
        priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
        priceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);
        priceByCurrency.setDeactivatedTprList(new ArrayList<>());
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

    public static PriceByCurrency buildPriceByCurrencyWithDeactivatedTpr(final String currency, final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList, List<PriceInfo> deactivatedTprs) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
        priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
        priceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);
        priceByCurrency.setDeactivatedTprList(deactivatedTprs);
        return priceByCurrency;
    }

    public static PriceByCurrency buildPriceByCurrencyWithDeactivatedTpr(final String currency, final List<PriceInfo> priceInfoList, List<PriceInfo> deactivatedTprs) {
        return buildPriceByCurrencyWithDeactivatedTpr(currency, priceInfoList, Collections.emptyList(), priceInfoList, deactivatedTprs);
    }

    public static PriceByCurrency buildPriceByCurrencyWithDeactivatedTpr(final List<PriceInfo> priceInfos, final List<PriceInfo> deactivatedTprs) {
        return buildPriceByCurrencyWithDeactivatedTpr(CURRENCY_DEFAULT, priceInfos, deactivatedTprs);
    }

    public static PriceByCurrency buildPriceByCurrencyWithDeactivatedTprAndTpr(final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList, final List<PriceInfo> deactivatedTprs) {
        return buildPriceByCurrencyWithDeactivatedTpr(CURRENCY_DEFAULT, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList, deactivatedTprs);
    }

    public static PriceByCurrency buildPriceByCurrencyWithDeactivatedTprNoMerged(final String currency, final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, List<PriceInfo> deactivatedTprs) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
        priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
        priceByCurrency.setDeactivatedTprList(deactivatedTprs);
        return priceByCurrency;
    }


    public static PriceByCurrency buildStorePriceByCurrencyWithDeactivatedTpr(final String currency, final List<PriceInfo> priceInfoList, List<PriceInfo> deactivatedTprs) {
        return buildPriceByCurrencyWithDeactivatedTpr(currency, Collections.emptyList(), priceInfoList,  priceInfoList, deactivatedTprs);
    }

    public static PriceByCurrency buildStorePriceByCurrencyWithDeactivatedTpr(final List<PriceInfo> priceInfos, final List<PriceInfo> deactivatedTprs) {
        return buildStorePriceByCurrencyWithDeactivatedTpr(CURRENCY_DEFAULT, priceInfos, deactivatedTprs);
    }

    public static PriceByCurrency buildPriceByCurrencyForMergedPriceInfo(final String currency, final List<PriceInfo> mergedPriceInfo, final List<PriceInfo> priceInfoList) {
        final List<PriceInfo> vkp0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)).collect(Collectors.toList());
        final List<PriceInfo> vka0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKA0)).collect(Collectors.toList());
        return buildPriceByCurrency(currency, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfo);
    }

    public static PriceByCurrency buildPriceByCurrencyForMergedPriceInfo(final List<PriceInfo> mergedPriceInfo, final PriceInfo... priceInfos) {
        return buildPriceByCurrencyForMergedPriceInfo(CURRENCY_DEFAULT, mergedPriceInfo, priceInfos);
    }

    public static PriceByCurrency buildPriceByCurrencyForMergedPriceInfo(final String currency, final List<PriceInfo> mergedPriceInfo, final PriceInfo... priceInfos) {
        return buildPriceByCurrencyForMergedPriceInfo(currency, mergedPriceInfo, Arrays.asList(priceInfos));
    }

    public static PriceByCurrency buildPriceByCurrencyForVkA0(final String currency, final List<PriceInfo> priceInfoList) {
        final List<PriceInfo> vkp0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)).collect(Collectors.toList());
        final List<PriceInfo> vka0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKA0)).collect(Collectors.toList());
        final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        mergedPriceInfoList.addAll(vkp0PriceInfoList);
        mergedPriceInfoList.addAll(vka0PriceInfoList);
        Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);

        return buildPriceByCurrency(currency, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
    }

    public static PriceByCurrency buildPriceByCurrencyForVkA0(final String currency, final PriceInfo... priceInfos) {
        return buildPriceByCurrencyForVkA0(currency, Arrays.asList(priceInfos));
    }


    public static PriceByCurrency buildPriceByCurrencyForVkA0(final PriceInfo... priceInfos) {
        return buildPriceByCurrencyForVkA0(CURRENCY_DEFAULT, priceInfos);
    }

    public static PriceByCurrency buildPriceByCurrencyWithoutMergedPriceInfoList(final String currency, final List<PriceInfo> priceInfoList) {
        final List<PriceInfo> vkp0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)).collect(Collectors.toList());
        final List<PriceInfo> vka0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKA0)).collect(Collectors.toList());
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
        priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
        priceByCurrency.setDeactivatedTprList(new ArrayList<>());
        return priceByCurrency;
    }

    public static PriceByCurrency buildPriceByCurrencyWithoutMergedPriceInfoList(final PriceInfo... vkp0PriceInfoList) {
        return buildPriceByCurrencyWithoutMergedPriceInfoList(CURRENCY_DEFAULT, Arrays.asList(vkp0PriceInfoList));
    }

    public static PriceByCurrency buildCurrencyForStoreWithDeactIndAndNoMergedInfo(final String currency, final List<PriceInfo> priceInfoList, final List<PriceInfo> deactivatedTprs) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        priceByCurrency.setVkp0PriceInfoList(new ArrayList<>());
        priceByCurrency.setVka0PriceInfoList(priceInfoList);
        priceByCurrency.setDeactivatedTprList(deactivatedTprs);
        return priceByCurrency;
    }

    public static PriceByCurrency buildPriceByCurrencyWhenVkp0IsDifferentFromMergedLayer(final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(CURRENCY_DEFAULT);
        priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
        priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
        priceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);
        priceByCurrency.setDeactivatedTprList(new ArrayList<>());
        return priceByCurrency;
    }
}
