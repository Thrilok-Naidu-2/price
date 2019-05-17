package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.AveragePriceUpdateEventMessage;
import com.marksandspencer.extractor.domain.kafka.EventMessage;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.RetailPrice;
import com.marksandspencer.extractor.service.PriceServiceImpl;
import com.marksandspencer.extractorevents.parser.MessageParser;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.BumValuesCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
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
        List<BumValuesCache> buomList = cacheLoader.getBumValuesCacheList();
        String bUom = "";
        for (BumValuesCache buomValues : buomList) {
            if (productId.equals(buomValues.getId())) {
                bUom = buomValues.getValue3();
            }
        }
        logger.info("****************CATCHWEIGHT FROM MEESSAGE: " + catchWeight);
        if ("cw".equals(catchWeight)) {
            if (PriceEnums.UnitOfPrice.KGM.equals(priceByUnitOfPrice.getUnitOfPrice())) {
                logger.info("****************MAKING KGM ACTIVE**************");
                priceByUnitOfPrice.setActive(true);
                priceByUnitOfPrice.getPriceByCurrency().get(0).getVka0PriceInfoList().forEach(priceInfo -> setAverageAmountForCatchweightProduct(priceByUnitOfPrice.getUnitOfPrice(), priceInfo, productId));
                priceByUnitOfPrice.getPriceByCurrency().get(0).getVkp0PriceInfoList().forEach(priceInfo -> setAverageAmountForCatchweightProduct(priceByUnitOfPrice.getUnitOfPrice(), priceInfo, productId));
                priceByUnitOfPrice.getPriceByCurrency().get(0).getMergedPriceInfoList().forEach(priceInfo -> setAverageAmountForCatchweightProduct(priceByUnitOfPrice.getUnitOfPrice(), priceInfo, productId));
            } else {
                logger.info("****************MAKING EA/LTR INACTIVE**************");
                priceByUnitOfPrice.setActive(false);
            }
        } else {
            if (bUom.equals(priceByUnitOfPrice.getUnitOfPrice().value())) {
                priceByUnitOfPrice.setActive(true);
                if (PriceEnums.UnitOfPrice.KGM.equals(priceByUnitOfPrice.getUnitOfPrice())) {
                    priceByUnitOfPrice.getPriceByCurrency().get(0).getVka0PriceInfoList().forEach(priceInfo -> setAverageAmountNull(priceInfo));
                    priceByUnitOfPrice.getPriceByCurrency().get(0).getVkp0PriceInfoList().forEach(priceInfo -> setAverageAmountNull(priceInfo));
                    priceByUnitOfPrice.getPriceByCurrency().get(0).getMergedPriceInfoList().forEach(priceInfo -> setAverageAmountNull(priceInfo));
                }
            } else {
                priceByUnitOfPrice.setActive(false);
            }
        }
    }

    private PriceInfo setAverageAmountForCatchweightProduct(final PriceEnums.UnitOfPrice uom, final PriceInfo priceInfo, String productId) {
        try {
            List<BumValuesCache> buomList = cacheLoader.getBumValuesCacheList();
            String bUom = "";
            String uomNum = "1";
            String uomDen = "1";

            for (BumValuesCache buomValues : buomList) {
                if (productId.equals(buomValues.getId())) {
                    uomNum = buomValues.getValue();
                    uomDen = buomValues.getValue2();
                }
            }
            if (!isNullOrEmpty(priceInfo.getAmount(), uomNum, uomDen)) {
                double amount = Double.valueOf(priceInfo.getAmount());
                double uomNumValue = Double.valueOf(uomNum);
                double uomDenValue = Double.valueOf(uomDen);
                double averageAmount = (amount / uomNumValue) * uomDenValue;
                BigDecimal roundedAmount = BigDecimal.valueOf(averageAmount).setScale(2, BigDecimal.ROUND_HALF_EVEN);
                priceInfo.setAverageAmount(roundedAmount.toString());
            } else {
                priceInfo.setAverageAmount(PriceEnums.NOT_DEFINED);
                logger.warn("Unable to calculate average amount as one or more of the inputs has null or empty value");
            }
        } catch (Exception exception) {
            throw new RuntimeException("Exception While setting average amount : " + exception);
        }
        return  priceInfo;

    }

    private PriceInfo setAverageAmountNull(final PriceInfo priceInfo) {
        try {
                priceInfo.setAverageAmount(null);
        } catch (Exception exception) {
            throw new RuntimeException("Exception While setting average amount : " + exception);
        }
        return  priceInfo;

    }

    protected boolean isNullOrEmpty(String... values) {

        boolean isAnyValueEmptyOrNull = false;
        for (String str : values) {
            if (str == null || str.isEmpty()) {
                isAnyValueEmptyOrNull = true;
            }
        }
        return isAnyValueEmptyOrNull;
    }

}