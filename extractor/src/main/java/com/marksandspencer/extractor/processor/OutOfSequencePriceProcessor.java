package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.component.OutOfSequencePriceArranger;
import com.marksandspencer.extractor.component.PriceArranger;
import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class OutOfSequencePriceProcessor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PriceHelper priceHelper;

    @Autowired
    private PriceRepositoryImpl priceRepositoryImpl;

    @Autowired
    private PriceAssembler priceAssembler;

    @Autowired
    private OutOfSequencePriceArranger outOfSequencePriceArranger;

    @Autowired
    private PriceArranger priceArranger;

    public void processPrice(final Price existingPrice, Price newPrice, ReconciliationData reconciliationData) {

        Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice);

        updateExistingPrice(updatedNewPrice, existingPrice, reconciliationData);
    }

    private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice, final ReconciliationData reconciliationData) {
        List<PriceHierarchy> priceHierarchies = priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
        if (priceHierarchies.size() > 0) {
            Price priceWithMergedDates = returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, priceHierarchies.get(0), reconciliationData, existingPrice.getCreatedTimeStamp());

            if (priceWithMergedDates != null) {
                String nodeId = priceHierarchies.get(0).getNodeId();
                Price mergedPriceInfoPrice = priceAssembler.createMergedPriceInfoList(priceWithMergedDates, nodeId);
                priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), nodeId);
                priceRepositoryImpl.updateHierarchy(mergedPriceInfoPrice);
            }
        } else {
            updatedNewPrice.setCreatedTimeStamp(existingPrice.getCreatedTimeStamp());
            Price mergedPrice = priceAssembler.createMergedPriceInfoList(updatedNewPrice, updatedNewPrice.getPriceHierarchies().get(0).getNodeId());
            priceRepositoryImpl.updateHierarchy(mergedPrice);
        }
        logger.info("Price Updated Successfully");
    }

    private Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final PriceHierarchy existingPriceHierarchy, final ReconciliationData reconciliationData, final Instant createdTimestamp) {
        final List<PriceByUnitOfPrice> newPricesByUnitOfPrice = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();
        List<PriceByUnitOfPrice> existingPricesByUnitOfPrice = existingPriceHierarchy.getPriceByUnitOfPriceList();
        final List<PriceByUnitOfPrice> updatedPricesByUnitOfPrice = new ArrayList<>();

        final PriceEnums.UnitOfPrice activeUnitOfPrice = priceAssembler.getActiveUnitOfPrice(existingPricesByUnitOfPrice);
        EnumSet.allOf(PriceEnums.UnitOfPrice.class).forEach(unitOfPrice -> {
            final Optional<PriceByUnitOfPrice> existingPriceByUnitOfPrice = priceAssembler.filterUnitOfPriceList(unitOfPrice, existingPricesByUnitOfPrice);
            final Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice = priceAssembler.filterUnitOfPriceList(unitOfPrice, newPricesByUnitOfPrice);
          //Interchange happens
            PriceByUnitOfPrice updatedPriceByUnitOfPrice = updateMatchingUnitOfPrice(activeUnitOfPrice, newPriceByUnitOfPrice, existingPriceByUnitOfPrice, reconciliationData, createdTimestamp, newPrice.getCreatedTimeStamp());
            if (null != updatedPriceByUnitOfPrice) {
                updatedPricesByUnitOfPrice.add(updatedPriceByUnitOfPrice);
            }
        });
        Price updatedPrice = null;
        if (updatedPricesByUnitOfPrice.size() > 0) {
            updatedPrice = priceAssembler.createPrice(newPrice, updatedPricesByUnitOfPrice, createdTimestamp);
            updatedPrice.getPriceHierarchies().get(0).setLastUpdated(existingPriceHierarchy.getLastUpdated());
        }

        return updatedPrice;
    }

    private PriceByUnitOfPrice updateMatchingUnitOfPrice(PriceEnums.UnitOfPrice activeUoM, Optional<PriceByUnitOfPrice> existingPriceByUnitOfPrice, Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice, ReconciliationData reconciliationData, Instant createdTimestamp, Instant existingTimeStamp) {
        PriceByUnitOfPrice updatedPriceByUnitOfPrice = null;
        if (existingPriceByUnitOfPrice.isPresent()) {
            PriceByUnitOfPrice existingPriceByUnitOfPriceInstance = existingPriceByUnitOfPrice.get();
            if (activeUoM != null) {
                existingPriceByUnitOfPriceInstance.setActive(existingPriceByUnitOfPriceInstance.getUnitOfPrice() == activeUoM);
            }
            if (newPriceByUnitOfPrice.isPresent()) {
                List<PriceByCurrency> mergedPriceByCurrencyList = splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPriceInstance.getPriceByCurrency(), newPriceByUnitOfPrice.get().getPriceByCurrency(), reconciliationData, createdTimestamp, existingTimeStamp);
                updatedPriceByUnitOfPrice = createPriceByUnitOfPrice(existingPriceByUnitOfPriceInstance, mergedPriceByCurrencyList);
            } else {
                updatedPriceByUnitOfPrice = existingPriceByUnitOfPriceInstance;
            }
        } else if (newPriceByUnitOfPrice.isPresent()) {
            updatedPriceByUnitOfPrice = newPriceByUnitOfPrice.get();
        }
        return updatedPriceByUnitOfPrice;
    }

    public List<PriceByCurrency> splitAndMergePriceByCurrencyDates(final List<PriceByCurrency> existingPriceByCurrencyList, final List<PriceByCurrency> newPriceByCurrencyList, ReconciliationData reconciliationData, Instant createdTimestamp, Instant existingTimeStamp) {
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

            mergedCurrenciesList = mergePriceByCurrencyLists(newPricesWithExistingCurrencies, existingPriceByCurrencyList, reconciliationData, createdTimestamp, existingTimeStamp);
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

    private List<PriceByCurrency> mergePriceByCurrencyLists(List<PriceByCurrency> newPriceByCurrencyList, List<PriceByCurrency> existingPriceByCurrencyList, ReconciliationData reconciliationData, Instant createdTimestamp, Instant existingTimeStamp) {

        List<PriceByCurrency> pricesByCurrencyList = new ArrayList<>();
        for (PriceByCurrency newPriceByCurrency : newPriceByCurrencyList) {
            PriceByCurrency existingPriceByCurrency = searchExistingPriceForNewCurrency(newPriceByCurrency.getCurrency(), existingPriceByCurrencyList);
            List<PriceInfo> updatedVkp0Dates;
            List<PriceInfo> lowPriorityPriceInfoList = existingPriceByCurrency.getVkp0PriceInfoList();
            List<PriceInfo> highPriorityPriceInfoList = newPriceByCurrency.getVkp0PriceInfoList();
            if (lowPriorityPriceInfoList.isEmpty()) {
                updatedVkp0Dates = highPriorityPriceInfoList;

            } else if (highPriorityPriceInfoList.isEmpty()) {
                updatedVkp0Dates = lowPriorityPriceInfoList;
            } else {
                updatedVkp0Dates =
                        outOfSequencePriceArranger.mergePriceInfoLists(lowPriorityPriceInfoList, highPriorityPriceInfoList, reconciliationData);

            }
//TODO
            List<PriceInfo> updatedVka0Dates = priceArranger.mergeVka0PriceInfoLists(existingPriceByCurrency.getVka0PriceInfoList(), newPriceByCurrency.getVka0PriceInfoList(), createdTimestamp, true, existingTimeStamp, new ArrayList<>());

            newPriceByCurrency.setVkp0PriceInfoList(updatedVkp0Dates);
            newPriceByCurrency.setVka0PriceInfoList(updatedVka0Dates);
            List<PriceInfo> mergedPriceInfoList = priceHelper.mergePriceInfo(updatedVkp0Dates, updatedVka0Dates);
            newPriceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);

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

    private PriceByUnitOfPrice createPriceByUnitOfPrice(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceByCurrency> updatedPriceByCurrencyList) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(existingPriceByUnitOfPrice.getUnitOfPrice());
        priceByUnitOfPrice.setActive(existingPriceByUnitOfPrice.isActive());
        priceByUnitOfPrice.setPriceByCurrency(updatedPriceByCurrencyList);

        return priceByUnitOfPrice;
    }


}
