package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.kafka.A11Report;
import com.marksandspencer.extractor.domain.kafka.Record;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.wrapper.PriceByCurrencyWrapper;
import com.marksandspencer.extractor.domain.wrapper.PriceByUnitOfPriceWrapper;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TprDeletionProcessor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected PriceRepository priceRepository;

    protected PriceEventProcessor priceEventProcessor;

    protected CacheLoader cacheLoader;

    @Autowired
    public TprDeletionProcessor(PriceRepository priceRepository, PriceEventProcessor priceEventProcessor, CacheLoader cacheLoader) {
        this.priceRepository = priceRepository;
        this.priceEventProcessor = priceEventProcessor;
        this.cacheLoader = cacheLoader;
    }

    public void deleteTprForStoreLevelPrice(A11Report a11Report) {
        List<GlnToSapSiteCodeCache> glnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
        a11Report.getSapIs().getRecord().stream()
                .forEach(record -> {

                    MDC.put("ProductId", record.getProductId());
                    MDC.put("sapSiteCode", record.getNodeId());
                    MDC.put("PromotionId", record.getPromotionId());

                    Optional<Price> existingPrice = priceRepository.findByProductId(record.getProductId());

                    if (existingPrice.isPresent()) {

                        Optional<GlnToSapSiteCodeCache> filteredGlnToSapSiteCodeCache = glnToSapSiteCodeCacheList.stream()
                                .filter(glnToSapSiteCodeCache -> glnToSapSiteCodeCache.getValue().equals(record.getNodeId()))
                                .findFirst();

                        if (filteredGlnToSapSiteCodeCache.isPresent()) {

                            Optional<PriceHierarchy> filteredHierarchy = existingPrice.get()
                                    .getPriceHierarchies()
                                    .stream()
                                    .filter(priceHierarchy -> priceHierarchy.getNodeId().equals(filteredGlnToSapSiteCodeCache.get().getId()) && priceHierarchy.getSapSiteCode().equals(filteredGlnToSapSiteCodeCache.get().getValue()))
                                    .findFirst();

                            if (filteredHierarchy.isPresent()) {

                                List<PriceByUnitOfPriceWrapper> priceByUnitOfPriceWrappers =  filteredHierarchy.get()
                                        .getPriceByUnitOfPriceList()
                                        .stream()
                                        .map(priceByUnitOfPrice -> parsePriceByUnitOfPrice(priceByUnitOfPrice, record))
                                        .collect(Collectors.toList());

                                List<PriceByUnitOfPrice> filteredPriceByUnitOfPrice = priceByUnitOfPriceWrappers.stream().map(priceByUnitOfPriceWrapper -> priceByUnitOfPriceWrapper.getPriceByUnitOfPrice()).collect(Collectors.toList());

                                filteredHierarchy.get().setPriceByUnitOfPriceList(filteredPriceByUnitOfPrice);
                                Price updatedPrice = updateThePriceRecordWithDeletedTprSegment(existingPrice.get(), filteredHierarchy.get(), filteredGlnToSapSiteCodeCache.get().getId());

                                Optional<Boolean> isPriceInfoSegmentUpdated = priceByUnitOfPriceWrappers.stream()
                                        .filter(priceByUnitOfPriceWrapper -> priceByUnitOfPriceWrapper.isPriceInfoSegmentUpdated())
                                        .map(priceByUnitOfPriceWrapper -> priceByUnitOfPriceWrapper.isPriceInfoSegmentUpdated()).findFirst();


                                if (isPriceInfoSegmentUpdated.isPresent()) {
                                    updatedPrice.setLastUpdatedNodeId(filteredGlnToSapSiteCodeCache.get().getId());
                                    priceRepository.save(updatedPrice);
                                    priceEventProcessor.publishEvent(record.getProductId());
                                    logger.info("The ProductId {} has been processed and saved", record.getProductId());
                                }

                            } else {
                                logger.info("NodeId {} is not present for Article {} in the price collection", filteredGlnToSapSiteCodeCache.get().getId() , record.getProductId());
                            }

                        } else {
                            logger.info("Skipping the TPR Deletion for article {} as the Gln Mapping for the given SapSiteCode {} is not available", record.getProductId(), record.getNodeId());
                        }

                    } else {
                        logger.info("Skipping the TPR Deletion for article {} as its not found in the price collection", record.getProductId());
                    }
                });
    }

    private Price updateThePriceRecordWithDeletedTprSegment(Price existingPrice, PriceHierarchy filteredPriceHierarchy, String gln) {

        int index = 0;
        for (PriceHierarchy hierarchy : existingPrice.getPriceHierarchies()) {
            if (hierarchy.getNodeId().equals(gln)) {
                existingPrice.getPriceHierarchies().remove(index);
                existingPrice.getPriceHierarchies().add(index, filteredPriceHierarchy);
                break;
            }
            index++;
        }
        return existingPrice;
    }


    private PriceByUnitOfPriceWrapper parsePriceByUnitOfPrice(PriceByUnitOfPrice priceByUnitOfPrice, Record record) {
        List<PriceByCurrency> priceByCurrency = priceByUnitOfPrice.getPriceByCurrency();
        List<PriceByCurrencyWrapper> priceByCurrencyWrappers = priceByCurrency.stream().map(priceByCurrency1 -> deleteTprSegment(priceByCurrency1, record)).collect(Collectors.toList());
        /*In at most all cases even though as per contract the priceByCurrency is an array but it will always have one element in it
        * Even if it has more than one index still even if single index updated out of all is enough to mark that particular node id as updated and intern we
        * have to generate a raw event*/
        Optional<Boolean> isPriceInfoSegmentUpdated = priceByCurrencyWrappers.stream()
                .filter(priceByCurrencyWrapper -> priceByCurrencyWrapper.isPriceInfoSegmentUpdated())
                .map(priceByCurrencyWrapper -> priceByCurrencyWrapper.isPriceInfoSegmentUpdated())
                .findFirst();

        if (isPriceInfoSegmentUpdated.isPresent()) {
            return new PriceByUnitOfPriceWrapper(true, priceByUnitOfPrice);
        } else {
            return new PriceByUnitOfPriceWrapper(false, priceByUnitOfPrice);
        }


    }

    private PriceByCurrencyWrapper deleteTprSegment(PriceByCurrency priceByCurrency1, Record record) {

        Optional<PriceInfo> filteredVka0 = priceByCurrency1.getVka0PriceInfoList().stream().filter(vka0Price -> vka0Price.getPromotion().equals(record.getPromotionId())).findFirst();
        Optional<PriceInfo> filteredMergedPrice = priceByCurrency1.getMergedPriceInfoList().stream().filter(mergedPrice -> mergedPrice.getPromotion().equals(record.getPromotionId())).findFirst();
        if (filteredVka0.isPresent() && filteredMergedPrice.isPresent()) {
            priceByCurrency1.getVka0PriceInfoList().remove(filteredVka0.get());
            priceByCurrency1.getMergedPriceInfoList().remove(filteredMergedPrice.get());
            logger.info("TPR Segment for Article {} with nodeId {} and PromotionId {} has been deleted in the VKAO's and MergedPriceList", record.getProductId(), record.getNodeId(), record.getPromotionId());
            return new PriceByCurrencyWrapper(true, priceByCurrency1);
        } else {
            logger.info("Skipping the TPR Deletion as the PriceInfoList with PromotionID {} for Article {} and  NodeId {} combination could not be found", record.getPromotionId(), record.getProductId(), record.getNodeId());
        }
        return  new PriceByCurrencyWrapper(false, priceByCurrency1);

    }
}
