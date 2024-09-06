package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.BuomValues;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import com.marksandspencer.extractor.helper.UomHelper;
import com.marksandspencer.utils.middleware.domain.BuomValuesCache;
import com.marksandspencer.utils.string.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class AveragePriceProcessor {

    private AveragePriceProcessor() {}

    private static final Logger logger = LoggerFactory.getLogger(AveragePriceProcessor.class);

    public static void setPriceInfoAveragePrice(PriceByUnitOfPrice priceByUnitOfPrice, String productId, List<BuomValuesCache> buomList) {
        List<List<PriceInfo>> priceInfoList = new ArrayList<>();
        priceByUnitOfPrice.getPriceByCurrency().forEach(priceInfo -> priceInfoList.add(priceInfo.getVkp0PriceInfoList()));
        priceByUnitOfPrice.getPriceByCurrency().forEach(priceInfo -> priceInfoList.add(priceInfo.getVka0PriceInfoList()));
        priceByUnitOfPrice.getPriceByCurrency().forEach(priceInfo -> priceInfoList.add(priceInfo.getMergedPriceInfoList()));
        priceInfoList.forEach(priceInfos -> priceInfos.forEach(priceInfo -> setAverageAmountForCatchweightProduct(priceInfo, productId, buomList)));
    }

    public static void nullifyPriceInfoAveragePrice(PriceByUnitOfPrice priceByUnitOfPrice) {
        List<List<PriceInfo>> priceInfoList = new ArrayList<>();
        priceByUnitOfPrice.getPriceByCurrency().forEach(priceInfo -> priceInfoList.add(priceInfo.getVkp0PriceInfoList()));
        priceByUnitOfPrice.getPriceByCurrency().forEach(priceInfo -> priceInfoList.add(priceInfo.getVka0PriceInfoList()));
        priceByUnitOfPrice.getPriceByCurrency().forEach(priceInfo -> priceInfoList.add(priceInfo.getMergedPriceInfoList()));
        priceInfoList.forEach(priceInfos -> priceInfos.forEach(AveragePriceProcessor::setAverageAmountNull));
    }

    public static PriceInfo setAverageAmountForCatchweightProduct(final PriceInfo priceInfo, String productId, List<BuomValuesCache> buomList) {
        try {
            BuomValues buomValue = UomHelper.getUomNumandDenValues(buomList, productId);
            if (!StringUtil.isNullOrEmpty(buomValue.getbUomDenomenator(), buomValue.getbUomNumerator()) && null != priceInfo.getAmount()) {
                double amount = priceInfo.getAmount().doubleValue();
                double uomNumValue = Double.parseDouble(buomValue.getbUomNumerator());
                double uomDenValue = Double.parseDouble(buomValue.getbUomDenomenator());
                double averageAmount = (amount / uomNumValue) * uomDenValue;
                BigDecimal roundedAmount = BigDecimal.valueOf(averageAmount).setScale(2, RoundingMode.HALF_EVEN);
                priceInfo.setAverageAmount(roundedAmount.toString());
            } else {
                priceInfo.setAverageAmount(PriceEnums.NOT_DEFINED);
                logger.warn("Unable to calculate average amount as one or more of the inputs has null or empty value");
            }
        } catch (Exception exception) {
            throw new PriceRuntimeExtractorException("Exception While setting average amount : " + exception);
        }
        return  priceInfo;

    }

    public static PriceInfo setAverageAmountNull(final PriceInfo priceInfo) {
        try {
            priceInfo.setAverageAmount(null);
        } catch (Exception exception) {
            throw new PriceRuntimeExtractorException("Exception While setting average amount : " + exception);
        }
        return  priceInfo;

    }
}
