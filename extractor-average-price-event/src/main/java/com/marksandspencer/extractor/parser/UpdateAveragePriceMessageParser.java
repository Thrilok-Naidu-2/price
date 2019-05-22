package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.AveragePriceUpdateEventMessage;
import com.marksandspencer.extractor.domain.kafka.EventMessage;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.RetailPrice;
import com.marksandspencer.extractor.helper.PriceInfoUpdate;
import com.marksandspencer.extractor.helper.UomHelper;
import com.marksandspencer.extractor.service.PriceServiceImpl;
import com.marksandspencer.extractorevents.parser.MessageParser;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.BuomValuesCache;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;


@Component
public class UpdateAveragePriceMessageParser implements MessageParser<AveragePriceUpdateEventMessage> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PriceServiceImpl priceServiceImpl;

    protected CacheLoader cacheLoader;

    @Autowired
    public UpdateAveragePriceMessageParser(PriceServiceImpl prirceServiceImpl, CacheLoader cacheLoader) {
        this.priceServiceImpl = prirceServiceImpl;
        this.cacheLoader = cacheLoader;
    }


    @Override
    public void parseAndSaveEventMessage(AveragePriceUpdateEventMessage adminPriceLabelUpdateEventMessage) {
        logger.info("Parsing message with eventId: " + adminPriceLabelUpdateEventMessage.getEventId());
        adminPriceLabelUpdateEventMessage.getEventMessages().forEach(eventMessage -> updatePriceRepo(adminPriceLabelUpdateEventMessage.getEventTime(), eventMessage));
    }


    public void updatePriceRepo(Instant eventTime, EventMessage eventMessage) {
        String productId = eventMessage.getProductId();
        String catchWeight = eventMessage.getChangeType();
        RetailPrice price =  priceServiceImpl.getPrice(productId);

        price.getPriceHierarchies().forEach(priceHierarchy -> updatePriceHierarchy(priceHierarchy, productId, catchWeight));

        logger.info("***********Price Update *********: {}", price.getProductId() );
        priceServiceImpl.savePrice(price);
    }

    public void updatePriceHierarchy(PriceHierarchy priceHierarchy, String productId, String catchWeight) {
        priceHierarchy.getPriceByUnitOfPriceList().forEach(priceByUnitOfPrice -> updatePriceByUnitOfPriceList(priceByUnitOfPrice, productId, catchWeight));
    }

    public void updatePriceByUnitOfPriceList(PriceByUnitOfPrice priceByUnitOfPrice, String productId, String catchWeight) {
        List<BuomValuesCache> buomList = cacheLoader.getBuomValuesCacheList();
        String bUom = UomHelper.getUomBaseValue(buomList, productId);
        if (StringUtils.isBlank(bUom)) {
            throw new NullPointerException("Base Uom is null for ProductId " + productId);
        }
        logger.info("****************CATCHWEIGHT FROM MEESSAGE: " + catchWeight);
        if ("cw".equals(catchWeight)) {
            if (PriceEnums.UnitOfPrice.KGM.equals(priceByUnitOfPrice.getUnitOfPrice())) {
                logger.info("****************MAKING KGM ACTIVE**************");
                priceByUnitOfPrice.setActive(true);
                PriceInfoUpdate.updatePriceInfo(priceByUnitOfPrice, false, productId, buomList);
            } else {
                logger.info("****************MAKING EA/LTR INACTIVE**************");
                priceByUnitOfPrice.setActive(false);
            }
        } else {
            if (bUom.equals(priceByUnitOfPrice.getUnitOfPrice().value())) {
                priceByUnitOfPrice.setActive(true);
                if (PriceEnums.UnitOfPrice.KGM.equals(priceByUnitOfPrice.getUnitOfPrice())) {
                    PriceInfoUpdate.updatePriceInfo(priceByUnitOfPrice, true, productId, buomList);
                }
            } else {
                priceByUnitOfPrice.setActive(false);
            }
        }
    }


}