package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceInfoFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceHelper {

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private PriceArranger priceArranger;

    private static final LocalDate END_OF_TIME = LocalDate.parse("9999-12-31");

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String EMPTY_STRING = " ";

    public static final String PRICE_INFO_MESSAGE = " PriceInfo :";

    public void setPriceArranger(PriceArranger priceArranger) {
        this.priceArranger = priceArranger;
    }

    public List<PriceByCurrency> arrangePriceByCurrencyDatesInSequence(final List<PriceByCurrency> priceByCurrencyList) {
        final List<PriceByCurrency> updatedPriceByCurrencyList = priceByCurrencyList
                .stream()
                .map(priceByCurrency -> arrangePriceByCurrencyDatesInSequence(priceByCurrency))
                .collect(Collectors.toList());
        return updatedPriceByCurrencyList;
    }

    public PriceByCurrency arrangePriceByCurrencyDatesInSequence(final PriceByCurrency priceByCurrency) {
        final PriceByCurrency updatedPriceByCurrency = new PriceByCurrency();
        updatedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());
        final List<PriceInfo> updatedVkpoPriceInfoList = arrangeDatesInSequence(priceByCurrency.getVkp0PriceInfoList());
        final List<PriceInfo> updatedVkaoPriceInfoList = arrangeDatesInSequence(priceByCurrency.getVka0PriceInfoList());
        updatedPriceByCurrency.setVkp0PriceInfoList(updatedVkpoPriceInfoList);
        updatedPriceByCurrency.setVka0PriceInfoList(updatedVkaoPriceInfoList);
        updatedPriceByCurrency.setDeactivatedTprList(priceByCurrency.getDeactivatedTprList());
        return updatedPriceByCurrency;
    }

//    public List<PriceInfo> createDeactivatedTprList(final List<PriceInfo> vka0PriceInfoList) {
////         return vka0PriceInfoList.stream().filter(priceInfo -> priceInfo.getPromotionDeactivationIndicator() != null && priceInfo.getPromotionDeactivationIndicator().equals(PriceConstants.PROMOTION_DEACTIVATION_IND)).collect(Collectors.toList());
//       List<PriceInfo> deActivatedTprList = new ArrayList<>();
//        for (PriceInfo priceInfo : vka0PriceInfoList) {
//            String promotionDeactInd = priceInfo.getPromotionDeactivationIndicator();
//            if (promotionDeactInd != null) {
//                if (promotionDeactInd.equals(PriceConstants.PROMOTION_DEACTIVATION_IND)) {
//                    deActivatedTprList.add(priceInfo);
//                }
//            }
//        }
//            return deActivatedTprList;
//
//    }

    public List<PriceInfo> mergePriceInfo(final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList) {
        List<PriceInfo> tempVkp0List = new ArrayList<>(vkp0PriceInfoList);
        List<PriceInfo> tempVka0List = new ArrayList<>(vka0PriceInfoList);
        List<PriceInfo> updatedMergedPriceInfoList = new ArrayList<>();
        List<PriceInfo> pastDatesList = new ArrayList<>();
        for (PriceInfo vkp0priceInfo : tempVkp0List) {
            if (!updatedMergedPriceInfoList.isEmpty()) {
                List<PriceInfo> tempMergedList = new ArrayList<>(updatedMergedPriceInfoList);
                pastDatesList = filterPastDates(tempMergedList, vkp0priceInfo);
                updatedMergedPriceInfoList = filterPriceInfoList(tempMergedList, vkp0priceInfo);
            }
            List<PriceInfo> mergedPriceInfoList = processVkp0(vkp0priceInfo, tempVka0List, updatedMergedPriceInfoList);

            updatedMergedPriceInfoList.addAll(mergedPriceInfoList);

            updatedMergedPriceInfoList.addAll(pastDatesList);
            updatedMergedPriceInfoList = updatedMergedPriceInfoList.stream().distinct().collect(Collectors.toList());
        }
        if (tempVkp0List.isEmpty()) {
            updatedMergedPriceInfoList.addAll(tempVka0List);
        }
        sortList(updatedMergedPriceInfoList);

        return updatedMergedPriceInfoList;
    }

    public void sortList(final List<PriceInfo> updatedMergedPriceInfoList) {
        Collections.sort(updatedMergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
    }

	/* Filters prices earlier to the given vkp0 price and adds those to a list and adds other prices to a different list.
	 This will stop the earlier prices being processed again and will add them unchanged. */

    private List<PriceInfo> filterPastDates(final List<PriceInfo> priceInfoList, PriceInfo priceInfo) {
        List<PriceInfo> pastDatesList = new ArrayList<>();
        for (PriceInfo tempPriceInfo : priceInfoList) {
            if (!tempPriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom())) {
                pastDatesList.add(tempPriceInfo);
            }

        }
        List<PriceInfo> updatedPastDatesList = new ArrayList<>();
        if (!pastDatesList.isEmpty()) {
            sortList(pastDatesList);
            PriceInfo pastPriceInfo = pastDatesList.get(pastDatesList.size() - 1);
            List<PriceInfo> modifiedPastDatesList = pastDatesList.stream().filter(priceInfo1 -> !priceInfo1.equals(pastPriceInfo)).collect(Collectors.toList());
            updatedPastDatesList.addAll(modifiedPastDatesList);
        } else {
            updatedPastDatesList = new ArrayList<>(pastDatesList);

        }
        return updatedPastDatesList;
    }

    private List<PriceInfo> filterPastDatesForVka0(final List<PriceInfo> priceInfoList, PriceInfo priceInfo) {
        List<PriceInfo> pastDatesList = new ArrayList<>();
        for (PriceInfo tempPriceInfo : priceInfoList) {
            if (tempPriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom()) && tempPriceInfo.getValidTo().isBefore(priceInfo.getValidFrom())) {
                pastDatesList.add(tempPriceInfo);
            }
        }

        List<PriceInfo> updatedPastDatesList = new ArrayList<>();
        if (!pastDatesList.isEmpty()) {
            sortList(pastDatesList);
            PriceInfo pastPriceInfo = pastDatesList.get(pastDatesList.size() - 1);
            List<PriceInfo> modifiedPastDatesList = pastDatesList.stream().filter(priceInfo1 -> !priceInfo1.equals(pastPriceInfo)).collect(Collectors.toList());
            updatedPastDatesList.addAll(modifiedPastDatesList);
        } else {
            updatedPastDatesList = new ArrayList<>(pastDatesList);
        }
        return updatedPastDatesList;
    }


    private List<PriceInfo> filterPriceInfoList(final List<PriceInfo> priceInfoList, PriceInfo priceInfo) {
        List<PriceInfo> updatedPriceInfoList = new ArrayList<>();
        List<PriceInfo> pastDatesList = new ArrayList<>();
        for (PriceInfo tempPriceInfo : priceInfoList) {
            if (isPastPriceInfo(priceInfo, tempPriceInfo)) {
                pastDatesList.add(tempPriceInfo);
            } else {
                updatedPriceInfoList.add(tempPriceInfo);

            }
        }
        if (!pastDatesList.isEmpty()) {
            sortList(pastDatesList);
            PriceInfo pastPriceInfo = pastDatesList.get(pastDatesList.size() - 1);
            updatedPriceInfoList.add(pastPriceInfo);
        }
        return updatedPriceInfoList;
    }

    private boolean isPastPriceInfo(final PriceInfo priceInfo, final PriceInfo tempPriceInfo) {
        return tempPriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom()) && !tempPriceInfo.getValidTo().isAfter(priceInfo.getValidFrom());
    }

    private List<PriceInfo> processVkp0(final PriceInfo vkp0PriceInfo, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> fullPriceInfoList) {
        List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        if (fullPriceInfoList != null) {
            mergedPriceInfoList.addAll(fullPriceInfoList);
        }
        mergedPriceInfoList.add(vkp0PriceInfo);
        List<PriceInfo> updatedMergedPriceInfoList = new ArrayList<>();
        List<PriceInfo> pastDatesList = new ArrayList<>();

        for (PriceInfo vka0PriceInfo : vka0PriceInfoList) {
//            if (isPromotionDeactivated(vka0PriceInfo)) {
//                if (updatedMergedPriceInfoList.isEmpty()) {
//
//                    updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
//
//                    updatedMergedPriceInfoList = updatedMergedPriceInfoList.stream().distinct().collect(Collectors.toList());
//                }
//            } else {
            if (!updatedMergedPriceInfoList.isEmpty()) {

                List<PriceInfo> tempMergedList = new ArrayList<>(updatedMergedPriceInfoList);
                pastDatesList = filterPastDatesForVka0(tempMergedList, vka0PriceInfo);
                updatedMergedPriceInfoList = filterPriceInfoList(tempMergedList, vka0PriceInfo);


            } else {
                updatedMergedPriceInfoList.addAll(mergedPriceInfoList);

                updatedMergedPriceInfoList = updatedMergedPriceInfoList.stream().distinct().collect(Collectors.toList());
            }
            mergedPriceInfoList = arrangeLayers(updatedMergedPriceInfoList, vka0PriceInfo);

            updatedMergedPriceInfoList = new ArrayList<>();
            updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
            updatedMergedPriceInfoList.addAll(pastDatesList);
            updatedMergedPriceInfoList = updatedMergedPriceInfoList.stream().distinct().collect(Collectors.toList());
//            }

        }
        if (vka0PriceInfoList.isEmpty()) {
            updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
        }


        return updatedMergedPriceInfoList;
    }

    private boolean isPromotionDeactivated(PriceInfo vka0PriceInfo) {
        String promotionDeactivationInd = vka0PriceInfo.getPromotionDeactivationIndicator();
        if (promotionDeactivationInd != null) {
            return promotionDeactivationInd.equals(PriceConstants.PROMOTION_DEACTIVATION_IND);
        } else {
            return false;
        }
    }

    private List<PriceInfo> arrangeLayers(final List<PriceInfo> priceInfoList, final PriceInfo newPriceInfo) {
        List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
        List<PriceInfo> updatedMergedPriceInfoList = new ArrayList<>(mergedPriceInfoList);
        for (final PriceInfo priceInfo : mergedPriceInfoList) {
            if (isVkp0EqualToVka0(newPriceInfo, priceInfo)) {
                updatedMergedPriceInfoList = arrangeEqualVkp0AndVkA0Layers(newPriceInfo, updatedMergedPriceInfoList, priceInfo);
            } else if (newPriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom())) {
                updatedMergedPriceInfoList = arrangeLayersWhenNewPriceInfoValidFromIsEarlier(newPriceInfo, updatedMergedPriceInfoList, priceInfo);
            } else if (newPriceInfo.getValidFrom().equals(priceInfo.getValidFrom())) {
                updatedMergedPriceInfoList = arrangeEqualValidFromLayers(newPriceInfo, updatedMergedPriceInfoList, priceInfo);
            } else if (newPriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom()) && (newPriceInfo.getValidTo().isAfter(priceInfo.getValidTo()) || (newPriceInfo.getValidTo().isEqual(priceInfo.getValidTo())))) {
                updatedMergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, newPriceInfo);
                updatedMergedPriceInfoList.remove(priceInfo);
            } else if (checkIfNewPriceInfoIsEarlier(newPriceInfo, priceInfo)) {
                updatedMergedPriceInfoList = arrangeLayersWhenNewPriceInfoIsEarlier(newPriceInfo, updatedMergedPriceInfoList, priceInfo);
            }
        }
        return updatedMergedPriceInfoList;
    }

    private List<PriceInfo> arrangeLayersWhenNewPriceInfoIsEarlier(final PriceInfo vka0PriceInfo, List<PriceInfo> mergedPriceInfoList, final PriceInfo priceInfo) {
        mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
        if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
            if (vka0PriceInfo.getValidTo().isAfter(priceInfo.getValidFrom()) || vka0PriceInfo.getValidTo().isEqual(priceInfo.getValidFrom())) {
                if (mergedPriceInfoList.contains(priceInfo)) {
                    mergedPriceInfoList.remove(priceInfo);
                }
                PriceInfo tempVkp0PriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
                mergedPriceInfoList.add(tempVkp0PriceInfo);
            }
        }
        return mergedPriceInfoList;
    }

    private boolean checkIfNewPriceInfoIsEarlier(final PriceInfo vka0PriceInfo, final PriceInfo priceInfo) {
        return vka0PriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom()) && (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo()));
    }

    private List<PriceInfo> arrangeEqualValidFromLayers(final PriceInfo vka0PriceInfo, List<PriceInfo> priceInfoList, final PriceInfo priceInfo) {
        List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
        if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
            mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
            mergedPriceInfoList = removePriceInfo(priceInfo, mergedPriceInfoList);
            if (priceInfo.getValidTo().isAfter(vka0PriceInfo.getValidTo())) {

                PriceInfo tempVkp0PriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
                mergedPriceInfoList.add(tempVkp0PriceInfo);
            }
        }
        if (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo())) {
            if (mergedPriceInfoList.contains(priceInfo)) {
                mergedPriceInfoList.remove(priceInfo);
            }
            PriceInfo tempVkp0PriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
            mergedPriceInfoList.add(tempVkp0PriceInfo);

        }
        return mergedPriceInfoList;
    }

    private List<PriceInfo> arrangeLayersWhenNewPriceInfoValidFromIsEarlier(final PriceInfo vka0PriceInfo, List<PriceInfo> priceInfoList, final PriceInfo priceInfo) {
        List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);

        if (priceInfo.getValidTo().isAfter(vka0PriceInfo.getValidFrom()) && priceInfo.getValidTo().isAfter(vka0PriceInfo.getValidTo())) {
            mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
            if (mergedPriceInfoList.contains(priceInfo)) {
                mergedPriceInfoList.remove(priceInfo);
            }
            PriceInfo tempVkp0PriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, null, vka0PriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
            mergedPriceInfoList.add(tempVkp0PriceInfo);
            tempVkp0PriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
            mergedPriceInfoList.add(tempVkp0PriceInfo);
        } else {
            if (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo())) {
                if (mergedPriceInfoList.contains(priceInfo)) {
                    mergedPriceInfoList.remove(priceInfo);
                }
                PriceInfo tempVkp0PriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
                mergedPriceInfoList.add(tempVkp0PriceInfo);
            }

            if (!priceInfo.getValidTo().isBefore(vka0PriceInfo.getValidFrom())) {
                if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
                    removePriceInfo(priceInfo, mergedPriceInfoList);
                    PriceInfo tempVkp0PriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, null, vka0PriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
                    mergedPriceInfoList.add(tempVkp0PriceInfo);
                } else {
                    mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, priceInfo);
                }
            }


            mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
        }
        return mergedPriceInfoList;
    }

    private List<PriceInfo> arrangeEqualVkp0AndVkA0Layers(final PriceInfo vka0PriceInfo, List<PriceInfo> priceInfoList, final PriceInfo priceInfo) {
        List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
        mergedPriceInfoList = removePriceInfo(priceInfo, mergedPriceInfoList);
        mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
        return mergedPriceInfoList;
    }

    private List<PriceInfo> removePriceInfo(final PriceInfo priceInfo, final List<PriceInfo> mergedPriceInfoList) {
        if (mergedPriceInfoList.contains(priceInfo)) {
            mergedPriceInfoList.remove(priceInfo);
        }
        return mergedPriceInfoList;
    }

    private List<PriceInfo> addToListIfPriceInfoDoesNotExist(final List<PriceInfo> priceInfoList, final PriceInfo priceInfo) {
        List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
        if (!mergedPriceInfoList.contains(priceInfo)) {
            mergedPriceInfoList.add(priceInfo);
        }
        return mergedPriceInfoList;
    }

    private boolean isVkp0EqualToVka0(final PriceInfo vka0PriceInfo, final PriceInfo priceInfo) {
        return vka0PriceInfo.getValidFrom().equals(priceInfo.getValidFrom()) && vka0PriceInfo.getValidTo().equals(priceInfo.getValidTo());
    }

    public List<PriceInfo> arrangeDatesInSequence(final List<PriceInfo> priceInfoList) {
        List<PriceInfo> updatedPriceinfo = new ArrayList<>();
        LocalDate tempValidFrom = null;
        LocalDate tempValidTo = null;
        for (PriceInfo priceInfo : priceInfoList) {
            if (priceInfo.getConditionType() == PriceEnums.ConditionType.TPR) {
                tempValidFrom = priceInfo.getValidFrom();
                tempValidTo = priceInfo.getValidTo();
            } else {
                if (tempValidFrom != null & tempValidTo != null) {
                    if (priceInfo.getValidFrom().isBefore(tempValidTo)) {
                        priceInfo.setValidFrom(tempValidTo.plus(1, ChronoUnit.DAYS));
                    }
                }
            }
            updatedPriceinfo.add(priceInfo);
        }
        return updatedPriceinfo;
    }

    public List<PriceByCurrency> splitAndMergePriceByCurrencyDates(final List<PriceByCurrency> existingPriceByCurrencyList, final List<PriceByCurrency> newPriceByCurrencyList, Instant createdTimeStamp, Instant existingTimeStamp) {
        List<PriceByCurrency> mergedCurrenciesList = new ArrayList<>();
        boolean isDifferentCurrencyType = true;
        String currency = "";
        for (final PriceByCurrency existingPriceByCurrency : existingPriceByCurrencyList) {
            final PriceByCurrency newPriceByCurrency = newPriceByCurrencyList.stream().filter(priceByCurrency -> priceByCurrency.getCurrency().equals(existingPriceByCurrency.getCurrency())).findFirst().orElse(null);
            if (newPriceByCurrency != null) {
                isDifferentCurrencyType = false;
            } else {
                currency = newPriceByCurrencyList.stream().filter(priceByCurrency -> !priceByCurrency.getCurrency().equals(existingPriceByCurrency.getCurrency())).findFirst().toString();
            }

            final List<PriceByCurrency> newPricesWithExistingCurrencies = newPriceByCurrencyList.stream().filter(priceByCurrency -> isCurrencyInList(priceByCurrency.getCurrency(), existingPriceByCurrencyList)).collect(Collectors.toList());
            final List<PriceByCurrency> newPricesWithoutExistingCurrencies = newPriceByCurrencyList.stream().filter(priceByCurrency1 -> !isCurrencyInList(priceByCurrency1.getCurrency(), existingPriceByCurrencyList)).collect(Collectors.toList());
            final List<PriceByCurrency> existingPricesWithoutNewCurrencies = existingPriceByCurrencyList.stream().filter(existingPriceByCurrency1 -> !isCurrencyInList(existingPriceByCurrency1.getCurrency(), newPriceByCurrencyList)).collect(Collectors.toList());

            mergedCurrenciesList = mergePriceByCurrencyLists(newPricesWithExistingCurrencies, existingPriceByCurrencyList, createdTimeStamp, existingTimeStamp);
            mergedCurrenciesList.addAll(newPricesWithoutExistingCurrencies);
            mergedCurrenciesList.addAll(existingPricesWithoutNewCurrencies);

        }
        if (isDifferentCurrencyType) {
            MDC.put("currency", currency);
            if (null != newPriceByCurrencyList && newPriceByCurrencyList.size() > 0 && null != newPriceByCurrencyList.get(0).getMergedPriceInfoList() && newPriceByCurrencyList.get(0).getMergedPriceInfoList().size() > 0) {
                MDC.put("createdTime", "" + newPriceByCurrencyList.get(0).getMergedPriceInfoList().get(0).getReconciliationData().getLastUpdated());
            }
            logger.warn("Prices with currency type different from the existing currency type found");
            MDC.remove("currency");
            MDC.remove("createdTime");
        }
        return mergedCurrenciesList;
    }

    private List<PriceByCurrency> mergePriceByCurrencyLists(List<PriceByCurrency> newPriceByCurrencyList, List<PriceByCurrency> existingPriceByCurrencyList, Instant createdTimeStamp, Instant existingTimeStamp) {

        List<PriceByCurrency> pricesByCurrencyList = new ArrayList<>();
        for (PriceByCurrency newPriceByCurrency : newPriceByCurrencyList) {
            PriceByCurrency existingPriceByCurrency = searchExistingPriceForNewCurrency(newPriceByCurrency.getCurrency(), existingPriceByCurrencyList);
            List<PriceInfo> updatedVkp0Dates = priceArranger.mergePriceInfoLists(existingPriceByCurrency.getVkp0PriceInfoList(), newPriceByCurrency.getVkp0PriceInfoList());
            List<PriceInfo> updatedVka0Dates = priceArranger.mergeVka0PriceInfoLists(existingPriceByCurrency.getVka0PriceInfoList(), newPriceByCurrency.getVka0PriceInfoList(), createdTimeStamp, false, existingTimeStamp, newPriceByCurrency.getDeactivatedTprList());
            newPriceByCurrency.setVkp0PriceInfoList(updatedVkp0Dates);
            newPriceByCurrency.setVka0PriceInfoList(updatedVka0Dates);
            //TODO
            List<PriceInfo> updatedDeactivatedTprs = priceArranger.mergeDeactivatedTprs(existingPriceByCurrency.getDeactivatedTprList(), newPriceByCurrency.getDeactivatedTprList());
            newPriceByCurrency.setDeactivatedTprList(updatedDeactivatedTprs);
            pricesByCurrencyList.add(newPriceByCurrency);
        }
        return pricesByCurrencyList;
    }

    private PriceByCurrency searchExistingPriceForNewCurrency(String newCurrency, List<PriceByCurrency> existingPriceInfoList) {
        return existingPriceInfoList.stream().filter(existingPriceByCurrency -> existingPriceByCurrency.getCurrency().equals(newCurrency)).findFirst().get();

    }

    private boolean isCurrencyInList(String newCurrency, List<PriceByCurrency> existingPriceInfoList) {
        return existingPriceInfoList.stream().filter(existingPriceByCurrency -> existingPriceByCurrency.getCurrency().equals(newCurrency)).findFirst().isPresent();

    }

    public List<PriceHierarchy> filterByNodeId(final Price price, final String nodeId) {
        return price.getPriceHierarchies().stream().filter(t -> t.getNodeId().equalsIgnoreCase(nodeId)).collect(Collectors.toList());
    }

    public List<PriceHierarchy> filterExistingPriceByNodeId(final Price existingPrice, final Price newPrice) {
        String nodeId = newPrice.getPriceHierarchies().get(0).getNodeId();
        return filterByNodeId(existingPrice, nodeId);
    }

    public boolean checkPriceIsLatest(final Price newPrice, final Price existingPrice) {
        return existingPrice == null || isPriceWithLatestUpdateForNode(newPrice, existingPrice);
    }

    private boolean isPriceWithLatestUpdateForNode(final Price newPrice, final Price existingPrice) {
        final PriceHierarchy newNode = newPrice.getPriceHierarchies().get(0);

        final PriceHierarchy existingNode = existingPrice.getPriceHierarchies().stream().filter(node -> node.getNodeId().equals(newNode.getNodeId())).findFirst().orElse(null);

        return existingNode == null || existingNode.getLastUpdated() == null || newNode.getLastUpdated().isAfter(existingNode.getLastUpdated());
    }

    public void logErrorMessage(final String message, final PriceInfo pastPriceInfo, final PriceInfo priceInfo) {
        logMessageInMdc(pastPriceInfo, priceInfo);
        logger.warn(message + pastPriceInfo.getConditionTypeSap() + PRICE_INFO_MESSAGE + pastPriceInfo.getValidFrom()
                + EMPTY_STRING + pastPriceInfo.getValidTo() + EMPTY_STRING + priceInfo.getConditionTypeSap()
                + PRICE_INFO_MESSAGE + priceInfo.getValidFrom() + EMPTY_STRING + priceInfo.getValidTo());
        removeMessageFromMdc();
    }

    public void logErrorMessage(String overlappingPricesFoundMessage, PriceInfo priceInfo) {
        logMessageInMdc(priceInfo);
        logger.warn(overlappingPricesFoundMessage + priceInfo.getConditionTypeSap() + PRICE_INFO_MESSAGE + priceInfo.getValidFrom()
                + EMPTY_STRING + priceInfo.getValidTo() + EMPTY_STRING);
    }

    private void removeMessageFromMdc() {
        MDC.remove("PreviousPriceValidFrom");
        MDC.remove("PreviousPriceValidTo");
        MDC.remove("CurrentPriceValidFrom");
        MDC.remove("CurrentPriceValidTo");
        MDC.remove("PreviousPrice");
        MDC.remove("PreviousPriceCreatedTimeStamp");
        MDC.remove("CurrentPrice");
        MDC.remove("CurrentPriceCreatedTimeStamp");
    }

    private void logMessageInMdc(PriceInfo pastPriceInfo, PriceInfo priceInfo) {
        MDC.put("PreviousPriceValidFrom", "" + pastPriceInfo.getValidFrom());
        MDC.put("PreviousPriceValidTo", "" + pastPriceInfo.getValidTo());
        MDC.put("CurrentPriceValidFrom", "" + priceInfo.getValidFrom());
        MDC.put("CurrentPriceValidTo", "" + priceInfo.getValidTo());
        MDC.put("PreviousPrice", "" + pastPriceInfo.getAmount());
        MDC.put("PreviousPriceCreatedTimeStamp", "" + pastPriceInfo.getReconciliationData().getLastUpdated());
        MDC.put("CurrentPrice", "" + priceInfo.getAmount());
        MDC.put("CurrentPriceCreatedTimeStamp", "" + priceInfo.getReconciliationData().getLastUpdated());
    }

    private void logMessageInMdc(PriceInfo priceInfo) {
        MDC.put("OverlappingPriceValidFrom", "" + priceInfo.getValidFrom());
        MDC.put("OverlappingPriceValidTo", "" + priceInfo.getValidTo());
        MDC.put("Price", "" + priceInfo.getAmount());
        MDC.put("OverLappingPriceCreatedTimeStamp", "" + priceInfo.getReconciliationData().getLastUpdated());
    }

}
