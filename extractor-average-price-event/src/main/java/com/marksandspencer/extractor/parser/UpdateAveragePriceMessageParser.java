package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.AveragePriceUpdateEventMessage;
import com.marksandspencer.extractor.domain.kafka.EventMessage;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.processor.AveragePriceProcessor;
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

    private static final String LEVEL_STORE = "STORE";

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
        cacheLoader.refreshBumValuesCache();
        String productId = eventMessage.getKey();
        String catchWeight = eventMessage.getChangeType();
        String i0016IdocNumber = eventMessage.getIdocNumber();
        Price price =  priceServiceImpl.getPrice(productId);

        if (null != price) {
            price.getPriceHierarchies().stream().filter(priceHierarchy -> LEVEL_STORE.equals(priceHierarchy.getLevel().value())).forEach(priceHierarchy -> updatePriceHierarchy(priceHierarchy, productId, catchWeight));
            logger.info("***********Price Update *********: {}", productId );
            price.setI0016IdocNumber(i0016IdocNumber);
            priceServiceImpl.savePrice(price);
            logger.info("After saving");
        } else {
            logger.info("No price found for productId : " + productId);
        }
    }

    public void updatePriceHierarchy(PriceHierarchy priceHierarchy, String productId, String catchWeight) {
        priceHierarchy.getPriceByUnitOfPriceList().forEach(priceByUnitOfPrice -> updatePriceByUnitOfPriceList(priceByUnitOfPrice, productId, catchWeight));

    }

    public void updatePriceByUnitOfPriceList(PriceByUnitOfPrice priceByUnitOfPrice, String productId, String catchWeight) {
        List<BuomValuesCache> buomList = cacheLoader.getBuomValuesCacheList();
        String bUom = UomHelper.getUomBaseValue(buomList, productId);
        logger.info("setting correct buom");
        if (StringUtils.isBlank(bUom)) {
            throw new NullPointerException("Base Uom is null for ProductId " + productId);
        }
        if ("KG".equals(bUom)) {
            bUom = "KGM";
        }
        if ("cw".equals(catchWeight)) {
            logger.info("catchweight change");
            if (PriceEnums.UnitOfPrice.KGM.equals(priceByUnitOfPrice.getUnitOfPrice())) {
                logger.info("KGM changes");
                priceByUnitOfPrice.setActive(true);
                AveragePriceProcessor.setPriceInfoAveragePrice(priceByUnitOfPrice, productId, buomList);
                logger.info("set av price value");
            } else {
                logger.info("EA changes");
                priceByUnitOfPrice.setActive(false);
            }
        } else {
            logger.info("Non catchweight change");
            if (bUom.equals(priceByUnitOfPrice.getUnitOfPrice().value())) {
                logger.info("buom equals unit of price");
                priceByUnitOfPrice.setActive(true);
            } else {
                priceByUnitOfPrice.setActive(false);
            }
            if (PriceEnums.UnitOfPrice.KGM.equals(priceByUnitOfPrice.getUnitOfPrice())) {
                AveragePriceProcessor.nullifyPriceInfoAveragePrice(priceByUnitOfPrice, productId, buomList);
                logger.info("Modified avg price to null");
            }
        }
    }

}