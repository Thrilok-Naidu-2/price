package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class PriceValidationHandler {

    @Autowired
    private PriceHelper priceHelper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String NON_CONTIGUOUS_PRICES_FOUND_MESSAGE = "Non contiguous prices found ";

    public static final String OVERLAPPING_PRICES_FOUND_MESSAGE = "Overlapping prices found ";

    private static final String CREATED_TIME = "createdTime";
    
    public void validatePrices(Price price) {
        price.getPriceHierarchies().stream().forEach(priceHierarchy -> validatePriceHierarchy(priceHierarchy));
    }

    private void validatePriceHierarchy(PriceHierarchy priceHierarchy) {

        priceHierarchy.getPriceByUnitOfPriceList().stream().forEach(priceByUnitOfPrice -> validateUnitOfPrice(priceByUnitOfPrice));
    }

    private void validateUnitOfPrice(PriceByUnitOfPrice priceByUnitOfPrice) {

        if (priceByUnitOfPrice.getPriceByCurrency().size() >= 2) {

            priceByUnitOfPrice.getPriceByCurrency().stream().forEach(priceByCurrency -> {
                MDC.put("currency", priceByCurrency.getCurrency());
                if (null != priceByCurrency.getVkp0PriceInfoList() && priceByCurrency.getVkp0PriceInfoList().size() > 0) {
                    MDC.put(CREATED_TIME, "" + priceByCurrency.getVkp0PriceInfoList().get(0).getReconciliationData().getLastUpdated());
                } else if (null != priceByCurrency.getVka0PriceInfoList() && priceByCurrency.getVka0PriceInfoList().size() > 0) {
                    MDC.put(CREATED_TIME, "" + priceByCurrency.getVka0PriceInfoList().get(0).getReconciliationData().getLastUpdated());
                }
                logger.warn("Multiple currencies found");
            });

            MDC.remove("currency");
            MDC.remove(CREATED_TIME);
        }

        priceByUnitOfPrice.getPriceByCurrency().stream().forEach(priceByCurrency -> {
            priceHelper.sortList(priceByCurrency.getVkp0PriceInfoList());
            priceHelper.sortList(priceByCurrency.getVka0PriceInfoList());
            checkForNonContiguousDates(priceByCurrency.getVkp0PriceInfoList());
            checkForOverlappingDates(priceByCurrency.getVkp0PriceInfoList());
            checkForOverlappingDates(priceByCurrency.getVka0PriceInfoList());
        });

    }

    private void checkForNonContiguousDates(List<PriceInfo> priceInfoList) {
        for (int i = 0; i < priceInfoList.size() - 1; i++) {
            PriceInfo pastPriceInfo = priceInfoList.get(i);
            PriceInfo priceInfo = priceInfoList.get(i + 1);
            if (!pastPriceInfo.getValidTo().plus(1, ChronoUnit.DAYS).equals(priceInfo.getValidFrom())) {
                logger.info("Non Contiguous prices found");
                priceHelper.logErrorMessage(NON_CONTIGUOUS_PRICES_FOUND_MESSAGE, pastPriceInfo, priceInfo);
            }
        }
    }

    private void checkForOverlappingDates(List<PriceInfo> priceInfoList) {
        for (int i = 0; i < priceInfoList.size() - 1; i++) {
            PriceInfo pastPriceInfo = priceInfoList.get(i);
            for (int j = i + 1; j <= priceInfoList.size() - 1; j++) {
                PriceInfo priceInfo = priceInfoList.get(j);
                if (!isNotOverlapping(pastPriceInfo, priceInfo)) {
                    logger.info("Overlapping prices found");
                    priceHelper.logErrorMessage(OVERLAPPING_PRICES_FOUND_MESSAGE, pastPriceInfo, priceInfo);
                }
            }
        }
    }



    private boolean isNotOverlapping(final PriceInfo pastPriceInfo, final PriceInfo priceInfo) {
        return priceInfo.getValidFrom().isAfter(pastPriceInfo.getValidFrom()) && priceInfo.getValidFrom().isAfter(pastPriceInfo.getValidTo());
    }
}
