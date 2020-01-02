package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import com.marksandspencer.extractor.domain.kafka.Payload;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.ProductCatchweightCache;
import com.marksandspencer.utils.middleware.service.M031Service;
import net.logstash.logback.encoder.org.apache.commons.lang.StringUtils;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Qualifier("RetailPriceJson")
public class RetailPriceJsonParser<T extends BasePriceMessage> implements BaseGenericPriceParser<T> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected CacheLoader cacheLoader;

    @Autowired
    private M031Service m031Service;

    public RetailPriceJsonParser(final CacheLoader cacheLoader1) {
        this.cacheLoader = cacheLoader1;
    }

    public List<Price> parse(final T message) {
        I2789Message i2789Message = (I2789Message)message;
        final List<Price> priceList = new ArrayList<>();

        final Payload payload = i2789Message.getPayload();
        if ((payload.getPrice() == null)) {
            logger.info(" Payload does not contain any price information.");
        }

        Instant createdTimeStamp = i2789Message.getCreatedAt();
        String messageId = i2789Message.getMessageId();
        String iDocNumber = i2789Message.getIdocNumber();
        String fullNodeId = payload.getPrice().getNodeID();
        String nodeId = null;
        try {
            nodeId = getNodeId(fullNodeId);
        } catch (Exception exception) {
            throw new RuntimeException("Exception While getting priceList/nodeId from M031 ", exception);
        }
        if (nodeId != null) {
            try {
                ReconciliationData reconciliationData = new ReconciliationData();
                reconciliationData.setLastUpdated(createdTimeStamp);
                reconciliationData.setMessageId(messageId);
                reconciliationData.setIdocNumber(iDocNumber);
                Price price = createPrice(payload.getPrice(), nodeId, reconciliationData);
                if (isPriceWithPriceInfos(price)) {
                    priceList.add(price);
                } else {
                    logger.warn("Product missing price info [productId= " + price.getProductId());
                }

            } catch (Exception exception) {
                logger.error("Exception while creating price or setting price attributes : " + exception.getMessage());
            }
        }
        return  priceList;
    }



    private Price createPrice(final Payload.Price priceMessage,final String nodeId, final ReconciliationData reconciliationData) {
        final Price price = new Price();
        price.setProductId(priceMessage.getProductId());
        MDC.put("productID", priceMessage.getProductId());
        price.setCreatedTimeStamp(reconciliationData.getLastUpdated());
       // boolean isCatchweightProduct = isCatchWeight(priceMessage.getProductId());
        boolean isCatchweightProduct = isCatchWeight(priceMessage.getCatchweightType());
        final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(priceMessage, nodeId, reconciliationData, isCatchweightProduct);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    private boolean isCatchWeight(PriceEnums.CatchweightFromSap catchweightFromSap) {
//        ProductCatchweightCache cacheEntry = this.cacheLoader.getProductCatchweightCacheList().stream()
//                .filter(productCatchweightCache -> productCatchweightCache.getId().equals(articleNumber)).findFirst().orElse(null);
//        if (cacheEntry == null) {
//            logError(articleNumber, "No entry found in the catchweight cache for article ");
//            return false;
//        }

        return PriceEnums.CatchweightFromSap.CW.equals(catchweightFromSap);
    }

    private void logError(final String articleNumber, final String errorMsg) {
        logger.error(errorMsg + articleNumber);
    }

    private List<PriceHierarchy> createPriceHierarchy(final Payload.Price priceMessage, String nodeId, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(nodeId);
        MDC.put("nodeId", priceMessage.getNodeID());
        priceHierarchy.setLastUpdated(reconciliationData.getLastUpdated());
        final PriceEnums.Level priceLevel = priceMessage.getLevel();


        if (priceLevel == PriceEnums.Level.STORE) {
            String sapSiteCode = StringUtils.right(nodeId, 4);
            priceHierarchy.setSapSiteCode(sapSiteCode);
        }

        priceHierarchy.setLevel(priceLevel);

        final PriceEnums.UnitOfPrice baseUom = priceMessage.getBaseTradeItemFormat();

        final List<Payload.PriceByCurrency> priceByCurrencies = priceMessage.getPriceByCurrency();

        final String activeUom = getActiveUom(baseUom, isCatchweightProduct);
        List<PriceEnums.UnitOfPrice> unitOfPrices = priceByCurrencies.stream().map(priceByCurrency -> priceByCurrency.getPriceInfo().getUnitOfPrice()).distinct().collect(Collectors.toList());
//priceByCurrencies.forEach(priceByCurrency ->
//        {
//            final List<PriceEnums.UnitOfPrice> tempUnitOfPrices =  priceByCurrency.getPriceInfoList().stream().map(priceInfo -> priceInfo.getUnitOfPrice()).collect(Collectors.toList());
//            unitOfPrices.addAll(tempUnitOfPrices);
//        }
//
//        );
      //  final List<PriceEnums.UnitOfPrice> unitOfPrices =  priceByCurrency.getPriceInfoList().stream().map(priceInfo -> priceInfo.getUnitOfPrice()).collect(Collectors.toList());

//        final List<PriceByUnitOfPrice> priceByUnitOfPriceList =  unitOfPrices.stream().filter(this::isPricedUom).map(uom -> formPriceByUnitOfPrice(priceMessage, uom, activeUom, reconciliationData, isCatchweightProduct)).filter(priceByUnitOfPrice -> priceByUnitOfPrice!= null);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList =  unitOfPrices.stream().filter(this::isPricedUom).map(uom -> createPriceByUnitOfPrice(priceMessage, uom, activeUom, reconciliationData, isCatchweightProduct)).filter(priceByUnitOfPrice -> priceByUnitOfPrice!= null).collect(Collectors.toList());


       // final List<PriceByUnitOfPrice> priceByUnitOfPriceList = null;

//        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = priceByCurrencies.stream().map(priceByCurrency -> createPriceByUnitOfPrice1())
//                .filter(this::isPricedUom)
//                .map(uom -> createPriceByUnitOfPrice(uom, activeUom, reconciliationData, isCatchweightProduct))
//                .filter(this::isPriceByUnitOfPriceWithPriceInfos)
//                .collect(Collectors.toList());

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        priceHierarchies.add(priceHierarchy);
        return priceHierarchies;
    }

//private PriceByUnitOfPrice formPriceByUnitOfPrice(Payload.Price priceMessage, PriceEnums.UnitOfPrice uom, String activeUom, ReconciliationData reconciliationData, boolean isCatchweightProduct) {
//
//    PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(priceMessage, uom, activeUom, reconciliationData, isCatchweightProduct);
//    if (isPriceByUnitOfPriceWithPriceInfos(priceByUnitOfPrice)) {
//        return priceByUnitOfPrice;
//    }
//    else {
//    return null;
//    }
//
//}

    private boolean isPriceByUnitOfPriceWithPriceInfos(final PriceByUnitOfPrice priceByUnitOfPrice) {
        return priceByUnitOfPrice != null && priceByUnitOfPrice.getPriceByCurrency().stream().anyMatch(priceByCurrency -> isPriceByCurrencyWithPriceInfos(priceByCurrency));
    }

    private boolean isPriceByCurrencyWithPriceInfos(final PriceByCurrency priceByCurrency) {
        return priceByCurrency != null && (!CollectionUtils.isEmpty(priceByCurrency.getVkp0PriceInfoList()) || !CollectionUtils.isEmpty(priceByCurrency.getVka0PriceInfoList()));
    }


    private boolean isPricedUom(final PriceEnums.UnitOfPrice uom) {
        return uom.toString().equalsIgnoreCase(PriceEnums.UnitOfPrice.KGM.toString()) || uom.toString().equalsIgnoreCase(PriceEnums.UnitOfPrice.EA.toString()) || uom.toString().equalsIgnoreCase(PriceEnums.UnitOfPrice.LTR.toString());
    }

    private String getActiveUom(PriceEnums.UnitOfPrice baseUom, boolean isCatchweightProduct) {
        return isCatchweightProduct ? PriceEnums.UnitOfPrice.KGM.toString() : baseUom.toString();
    }

    private List<PriceByCurrency> createPriceByCurrencyList(final PriceEnums.UnitOfPrice unitOfPrice, final Payload.Price price,final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final List<String> currencies = getCurrenciesFromPriceByCurrency(price);
        final List<PriceByCurrency> priceByCurrencyList = currencies.stream().map(currency -> createPriceByCurrency(unitOfPrice, currency, price.getPriceByCurrency(), reconciliationData, isCatchweightProduct)).collect(Collectors.toList());
        return priceByCurrencyList;
    }

    private List<String> getCurrenciesFromPriceByCurrency(final Payload.Price price) {
        final List<String> currencies = new ArrayList<>();

        final List<Payload.PriceByCurrency> priceByCurrencies = price.getPriceByCurrency();
        if (priceByCurrencies != null) {
            currencies.addAll(priceByCurrencies.stream()
                    .map(priceByCurrency -> priceByCurrency.getCurrency())
                    .distinct()
                    .collect(Collectors.toList())
            );
        }
        return currencies;
    }

   private PriceByCurrency createPriceByCurrency(final PriceEnums.UnitOfPrice unitOfPrice, final String currency, final List<Payload.PriceByCurrency> priceByCurrencies, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
      //  List<PriceInfo> priceInfoList = null;
       final List<PriceInfo> priceInfoList =  priceByCurrencies.stream().filter(priceByCurrency1 -> priceByCurrency1.getCurrency().equalsIgnoreCase(currency)).map(priceByCurrency1 -> createPriceInfo(unitOfPrice, priceByCurrency1, reconciliationData)).filter(priceInfo -> priceInfo.getValidFrom() !=null).collect(Collectors.toList());

//       priceByCurrencies.forEach(priceByCurrency1 -> {
//           final PriceInfo tempPriceInfoList =  createPriceInfo(currency, priceByCurrency1, reconciliationData, isCatchweightProduct);
//           priceInfoList.addAll(tempPriceInfoList);
//         });

       // final List<PriceInfo> priceInfoList = createPriceInfo(currency, priceByCurrencies, reconciliationData, isCatchweightProduct);
        List<PriceInfo> vkp0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)).collect(Collectors.toList());
        List<PriceInfo> vka0PriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKA0)).collect(Collectors.toList());
        List<PriceInfo> zmspPriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.ZMSP)).collect(Collectors.toList());

        if (!zmspPriceInfoList.isEmpty()) {
            priceByCurrency.setVkp0PriceInfoList(zmspPriceInfoList);
            priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
        } else {
            priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
            priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
        }
        return priceByCurrency;
    }

    private PriceByUnitOfPrice createPriceByUnitOfPrice(final Payload.Price price, final PriceEnums.UnitOfPrice uom, final String activeUom, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {

            final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
            priceByUnitOfPrice.setUnitOfPrice(uom);

            final boolean active = uom.toString().equalsIgnoreCase(activeUom);
            priceByUnitOfPrice.setActive(active);

            final List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyList(uom, price, reconciliationData, isCatchweightProduct);

            priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);

        if (isPriceByUnitOfPriceWithPriceInfos(priceByUnitOfPrice)) {
            return priceByUnitOfPrice;
        }
        else {
            return null;
        }
        }



        private PriceInfo createPriceInfo(final PriceEnums.UnitOfPrice unitOfPrice, final Payload.PriceByCurrency priceByCurrency, final ReconciliationData reconciliationData) {
        PriceInfo priceInfo = new PriceInfo();
        boolean markdownIndicator = false;

            Payload.PriceInfo priceInfoMsg = priceByCurrency.getPriceInfo();
            try {
                if (priceInfoMsg != null ) {

                    if(priceInfoMsg.getUnitOfPrice().equals(unitOfPrice)) {

                        String conditionTypeSapJson = PriceEnums.ConditionTypeSapJson.valueOf(priceInfoMsg.getConditionType().toString()).toString();
                        priceInfo.setConditionTypeSap(PriceEnumUtil.parseConditionTypeSap(conditionTypeSapJson));
                        if (priceInfoMsg.getMarkdownIndicator() != null) {
                            markdownIndicator = priceInfoMsg.getMarkdownIndicator().equalsIgnoreCase("Y");
                        }
                        priceInfo.setConditionType(priceInfoMsg.getConditionType());
                        priceInfo.setAmount(new BigDecimal(priceInfoMsg.getAmount()));
                        priceInfo.setUnitQty(Integer.parseInt(priceInfoMsg.getUnitQty()));
                        priceInfo.setValidFrom(parseDate(priceInfoMsg.getValidFrom()));
                        priceInfo.setValidTo(parseDate(priceInfoMsg.getValidTo()));
                        priceInfo.setReconciliationData(reconciliationData);
                        priceInfo.setMarkdownIndicator(markdownIndicator);
                        priceInfo.setPromotion(priceInfoMsg.getPromotion());
                        priceInfo.setPromotionDescription(priceInfoMsg.getPromotionDescription());
                        priceInfo.setTprType(priceInfoMsg.getTprType());
                        priceInfo.setTprDescription(priceInfoMsg.getTprDescription());
//                        if (isCatchweightProduct && priceInfoMsg.getUnitOfPrice().equals(PriceEnums.UnitOfPrice.KGM.value())) {
//                            priceInfo.setAverageAmount(priceInfoMsg.getAverageAmount());
//                        }
                        priceInfo.setAverageAmount(priceInfoMsg.getAverageAmount());
                    }
                } else {
                    logger.warn("No price infos found for priceByCurrency: " + priceByCurrency);
                }

            } catch (Exception exception) {
                throw new RuntimeException("Exception While creating price info from uomCondition : " + exception);
            }
        return priceInfo;
    }

    private boolean isPriceWithPriceInfos(final Price price) {
        return price != null && isPriceHierarchyListWithPriceInfos(price.getPriceHierarchies());
    }

    private boolean isPriceHierarchyListWithPriceInfos(final List<PriceHierarchy> priceHierarchyList) {
        return priceHierarchyList != null && priceHierarchyList.stream().anyMatch(priceHierarchy -> isPriceHierarchyWithPriceInfos(priceHierarchy));
    }

    private boolean isPriceHierarchyWithPriceInfos(final PriceHierarchy priceHierarchy) {
        return priceHierarchy != null && isPriceByUnitOfPriceListWithPriceInfos(priceHierarchy.getPriceByUnitOfPriceList());
    }

    private boolean isPriceByUnitOfPriceListWithPriceInfos(final List<PriceByUnitOfPrice> priceByUnitOfPriceList) {
        return priceByUnitOfPriceList != null && priceByUnitOfPriceList.stream().anyMatch(priceByUnitOfPrice -> isPriceByUnitOfPriceWithPriceInfos(priceByUnitOfPrice));
    }

    public String getNodeId(final String nodeId) throws Exception {
        return m031Service.getPriceListFromSiteRef(nodeId);
    }

    protected LocalDate parseDate(final String date) {
       return   LocalDate.parse(date);
    }

    protected   String getIdocNumber(final PriceMessage priceMessage) {
        return priceMessage.getIdocNumber();
    }
}
