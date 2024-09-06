package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PriceAssembler {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PriceHelper priceHelper;

    public PriceAssembler(PriceHelper priceHelper) {
        this.priceHelper = priceHelper;
    }

    public Price returnPriceWithValidDatesArrangedinSequence(final Price newPrice) {
        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();

        final List<PriceByUnitOfPrice> arrangedPriceByUnitOfPriceList = priceByUnitOfPriceList.stream()
                .map(priceByUnitOfPrice -> arrangeDatesInSequence(priceByUnitOfPrice))
                .collect(Collectors.toList());

        Price updatedPrice = createPrice(newPrice, arrangedPriceByUnitOfPriceList, newPrice.getCreatedTimeStamp());
        return updatedPrice;
    }

    public Price createMergedPriceInfoList(final Price price, String updatedNode) {
        List<PriceHierarchy> mergedPriceHierarchies = price.getPriceHierarchies().stream().map(priceHierarchy -> mergePriceHierarchy(priceHierarchy)).collect(Collectors.toList());
        Price mergedPrice = new Price();
        mergedPrice.setCreatedTimeStamp(price.getCreatedTimeStamp());
        mergedPrice.setProductId(price.getProductId());
        mergedPrice.setAssortmentListType(price.getAssortmentListType());
        mergedPrice.setPriceHierarchies(mergedPriceHierarchies);
        mergedPrice.setLastUpdatedNodeId(updatedNode);
        logger.info("LastUpdatedNodeId set as:{} at createMergedPriceInfoList", mergedPrice.getLastUpdatedNodeId());
        return mergedPrice;
    }

    private PriceHierarchy mergePriceHierarchy(final PriceHierarchy priceHierarchy) {
        List<PriceByUnitOfPrice> mergedPriceByUnitOfPrice = priceHierarchy.getPriceByUnitOfPriceList().stream().map(priceByUnitOfPrice -> mergePriceByUnitOfPrice(priceByUnitOfPrice)).collect(Collectors.toList());
        PriceHierarchy mergedPriceHierarchy = new PriceHierarchy();
        mergedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());
        mergedPriceHierarchy.setLastUpdated(priceHierarchy.getLastUpdated());
        mergedPriceHierarchy.setLevel(priceHierarchy.getLevel());
        mergedPriceHierarchy.setSapSiteCode(priceHierarchy.getSapSiteCode());
        mergedPriceHierarchy.setPriceByUnitOfPriceList(mergedPriceByUnitOfPrice);
        return mergedPriceHierarchy;
    }

    private PriceByUnitOfPrice mergePriceByUnitOfPrice(final PriceByUnitOfPrice priceByUnitOfPrice) {
        List<PriceByCurrency> mergedPriceByCurrency = priceByUnitOfPrice.getPriceByCurrency().stream().map(priceByCurrency -> mergePriceByCurrency(priceByCurrency)).collect(Collectors.toList());
        PriceByUnitOfPrice mergedPriceByUnitOfPrice = new PriceByUnitOfPrice();
        mergedPriceByUnitOfPrice.setActive(priceByUnitOfPrice.isActive());
        mergedPriceByUnitOfPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());
        mergedPriceByUnitOfPrice.setPriceByCurrency(mergedPriceByCurrency);
        return mergedPriceByUnitOfPrice;
    }

    private PriceByCurrency mergePriceByCurrency(final PriceByCurrency priceByCurrency) {
        PriceByCurrency updatedPriceByCurrency = new PriceByCurrency();
        updatedPriceByCurrency.setVkp0PriceInfoList(priceByCurrency.getVkp0PriceInfoList());
        updatedPriceByCurrency.setVka0PriceInfoList(priceByCurrency.getVka0PriceInfoList());
        updatedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());
        List<PriceInfo> tempVkp0List = new ArrayList<>(priceByCurrency.getVkp0PriceInfoList());
        List<PriceInfo> tempVka0List = new ArrayList<>(priceByCurrency.getVka0PriceInfoList());
        List<PriceInfo> mergedPriceInfoList = priceHelper.mergePriceInfo(tempVkp0List, tempVka0List);
        updatedPriceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);
        List<PriceInfo> deactivatedTprList = priceByCurrency.getDeactivatedTprList();
        if (deactivatedTprList == null) {
            deactivatedTprList = new ArrayList<>();
        }
        updatedPriceByCurrency.setDeactivatedTprList(deactivatedTprList);
        logger.info("DeactivatedTpr list size in the merged layer " + updatedPriceByCurrency.getDeactivatedTprList().size());
        return updatedPriceByCurrency;
    }

    private PriceByUnitOfPrice arrangeDatesInSequence(final PriceByUnitOfPrice priceByUnitOfPrice) {
        final List<PriceByCurrency> arrangedPriceByCurrency = priceHelper.arrangePriceByCurrencyDatesInSequence(priceByUnitOfPrice.getPriceByCurrency());
        return createPriceByUnitOfPrice(priceByUnitOfPrice, arrangedPriceByCurrency);
    }

    public Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final PriceHierarchy existingPriceHierarchy, final Instant existingTimeStamp) {

        final List<PriceByUnitOfPrice> newPricesByUnitOfPrice = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();
        List<PriceByUnitOfPrice> existingPricesByUnitOfPrice = existingPriceHierarchy.getPriceByUnitOfPriceList();
        final List<PriceByUnitOfPrice> updatedPricesByUnitOfPrice = new ArrayList<>();
        final PriceEnums.UnitOfPrice activeUnitOfPrice = getActiveUnitOfPrice(newPricesByUnitOfPrice);
        EnumSet.allOf(PriceEnums.UnitOfPrice.class).forEach(unitOfPrice -> {
            final Optional<PriceByUnitOfPrice> existingPriceByUnitOfPrice = filterUnitOfPriceList(unitOfPrice, existingPricesByUnitOfPrice);
            final Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice = filterUnitOfPriceList(unitOfPrice, newPricesByUnitOfPrice);
            PriceByUnitOfPrice updatedPriceByUnitOfPrice = updateMatchingUnitOfPrice(activeUnitOfPrice, existingPriceByUnitOfPrice, newPriceByUnitOfPrice, newPrice.getCreatedTimeStamp(), existingTimeStamp);
            if (null != updatedPriceByUnitOfPrice) {
                updatedPricesByUnitOfPrice.add(updatedPriceByUnitOfPrice);
            }
        });

        Price updatedPrice = createPrice(newPrice, updatedPricesByUnitOfPrice, newPrice.getCreatedTimeStamp());
        return updatedPrice;
    }

    private PriceByUnitOfPrice updateMatchingUnitOfPrice(PriceEnums.UnitOfPrice activeUoM, Optional<PriceByUnitOfPrice> existingPriceByUnitOfPrice, Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice, Instant createdTimeStamp, Instant existingTimeStamp) {
        PriceByUnitOfPrice updatedPriceByUnitOfPrice = null;
        if (existingPriceByUnitOfPrice.isPresent()) {
            PriceByUnitOfPrice existingPriceByUnitOfPriceInstance = existingPriceByUnitOfPrice.get();
            if (activeUoM != null) {
                existingPriceByUnitOfPriceInstance.setActive(existingPriceByUnitOfPriceInstance.getUnitOfPrice() == activeUoM);
            }
            if (newPriceByUnitOfPrice.isPresent()) {
                List<PriceByCurrency> mergedPriceByCurrencyList = priceHelper.splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPriceInstance.getPriceByCurrency(), newPriceByUnitOfPrice.get().getPriceByCurrency(), createdTimeStamp, existingTimeStamp);
                updatedPriceByUnitOfPrice  = createPriceByUnitOfPrice(existingPriceByUnitOfPriceInstance, mergedPriceByCurrencyList);
            } else {
                updatedPriceByUnitOfPrice = existingPriceByUnitOfPriceInstance;
            }
        } else if (newPriceByUnitOfPrice.isPresent()) {
            updatedPriceByUnitOfPrice = newPriceByUnitOfPrice.get();
        }
        return updatedPriceByUnitOfPrice;
    }

    public PriceEnums.UnitOfPrice getActiveUnitOfPrice(List<PriceByUnitOfPrice> newPricesByUnitOfPrice) {
        List<PriceByUnitOfPrice> activePricesByUnitOfPriceInIncomingRequest = newPricesByUnitOfPrice.stream().filter(priceByUnitOfPrice -> priceByUnitOfPrice.isActive()).collect(Collectors.toList());
        PriceEnums.UnitOfPrice activeUoM = null;
        if (!CollectionUtils.isEmpty(activePricesByUnitOfPriceInIncomingRequest)) {
            if (activePricesByUnitOfPriceInIncomingRequest.size() > 1) {
                logger.warn("More than one active price by unit of price found for price update");
            }
            activeUoM = activePricesByUnitOfPriceInIncomingRequest.get(0).getUnitOfPrice();
        } else {
            logger.warn("No active price by unit of price found for price update");
        }
        return activeUoM;
    }

    private PriceByUnitOfPrice createPriceByUnitOfPrice(final PriceByUnitOfPrice priceByUnitOfPrice, final List<PriceByCurrency> updatedPriceByCurrencyList) {
        final PriceByUnitOfPrice updatedPriceByUnitOfPrice = priceByUnitOfPrice.clone();
        updatedPriceByUnitOfPrice.setPriceByCurrency(updatedPriceByCurrencyList);
        return updatedPriceByUnitOfPrice;
    }

    public Optional<PriceByUnitOfPrice> filterUnitOfPriceList(final PriceEnums.UnitOfPrice unitOfPrice, final List<PriceByUnitOfPrice> priceByUnitOfPriceList) {
        final List<PriceByUnitOfPrice> filterResultList = priceByUnitOfPriceList.stream()
                .filter(priceByUnitOfPrice -> priceByUnitOfPrice.getUnitOfPrice().equals(unitOfPrice))
                .collect(Collectors.toList());

        Optional<PriceByUnitOfPrice> filterResult = Optional.empty();

        if (filterResultList.size() > 0) {
            if (filterResultList.size() > 1) {
                logger.warn("More than one price by unit of price found for price creation");
            }
            filterResult = Optional.of(filterResultList.get(0));
        }

        return filterResult;
    }

    public Price createPrice(final Price newPrice, List<PriceByUnitOfPrice> priceByUnitOfPriceList, final Instant createdTimestamp) {
        Price price = new Price();
        price.setCreatedTimeStamp(createdTimestamp);
        price.setProductId(newPrice.getProductId());
        price.setAssortmentListType(newPrice.getAssortmentListType());
        PriceHierarchy priceHierarchy = newPrice.getPriceHierarchies().get(0);
        price.setLastUpdatedNodeId(priceHierarchy.getNodeId());
        logger.info("LastUpdatedNodeId set as:{} at createPrice", price.getLastUpdatedNodeId());
        price.setPriceHierarchies(createPriceHierarchy(priceByUnitOfPriceList, priceHierarchy));
        return price;
    }

    private List<PriceHierarchy> createPriceHierarchy(List<PriceByUnitOfPrice> priceByUnitOfPriceList, final PriceHierarchy newPriceHierarchy) {
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
        priceHierarchy.setLevel(newPriceHierarchy.getLevel());
        priceHierarchy.setSapSiteCode(newPriceHierarchy.getSapSiteCode());
        priceHierarchy.setLastUpdated(newPriceHierarchy.getLastUpdated());
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        return priceHierarchies;
    }

}
