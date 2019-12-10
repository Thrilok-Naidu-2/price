package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import com.marksandspencer.extractor.domain.kafka.Payload;
import com.marksandspencer.extractor.domain.kafka.PriceCondition;
import com.marksandspencer.extractor.domain.kafka.PriceConditionValue;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.kafka.PricedArticle;
import com.marksandspencer.extractor.domain.kafka.UnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.ProductCatchweightCache;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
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
public class RetailPriceJsonParser extends GenericPriceParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected CacheLoader cacheLoader;

    public RetailPriceJsonParser(final CacheLoader cacheLoader, final CacheLoader cacheLoader1) {
        super(cacheLoader);
        this.cacheLoader = cacheLoader1;
    }

    @Autowired
    public List<Price> parse(final BasePriceMessage message) {
        final List<Price> priceList = new ArrayList<>();

        final List<? extends PricedArticle> pricedArticleList = message.getPricedArticles();
        final int articleSize = (pricedArticleList != null ? pricedArticleList.size() : 0);
        int priceMissingProductsCount = 0;
        logger.info(articleSize + " Product(s) found.");

        Instant createdTimeStamp = message.getCreatedAt();
        String messageId = message.getMessageId();
        String iDocNumber = message.getIdocNumber();
        for (final PricedArticle pricedArticle : pricedArticleList) {
            String nodeId = null;
            try {
                nodeId = getNodeId(pricedArticle);
            } catch (Exception exception) {
                throw new RuntimeException("Exception While getting priceList/nodeId from M031 ", exception);
            }
            if (nodeId != null) {
                try {
                    ReconciliationData reconciliationData = new ReconciliationData();
                    reconciliationData.setLastUpdated(createdTimeStamp);
                    reconciliationData.setMessageId(messageId);
                    reconciliationData.setIdocNumber(iDocNumber);
                    Price price = createPrice(pricedArticle, nodeId, reconciliationData);
                    if (isPriceWithPriceInfos(price)) {
                        priceList.add(price);
                    } else {
                        logger.warn("Product missing price info [" + (++priceMissingProductsCount) + "] : productId= " + price.getProductId());
                    }

                } catch (Exception exception) {
                    logger.error("Exception while creating price or setting price attributes : " + exception.getMessage());
                }
            }
        }
        return priceList;
    }

    private Price createPrice(final Payload.Price priceMessage,final String nodeId, final ReconciliationData reconciliationData) {
        final Price price = new Price();
        price.setProductId(priceMessage.getProductId());
        MDC.put("productID", priceMessage.getProductId());
        price.setCreatedTimeStamp(reconciliationData.getLastUpdated());
        boolean isCatchweightProduct = isCatchWeight(priceMessage.getProductId());
        final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(pricedArticle, nodeId, reconciliationData, isCatchweightProduct);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    private boolean isCatchWeight(String articleNumber) {
        ProductCatchweightCache cacheEntry = this.cacheLoader.getProductCatchweightCacheList().stream()
                .filter(productCatchweightCache -> productCatchweightCache.getId().equals(articleNumber)).findFirst().orElse(null);
        if (cacheEntry == null) {
            logError(articleNumber, "No entry found in the catchweight cache for article ");
            return false;
        }

        return PriceEnums.Catchweight.CATCHWEIGHT.toString().equals(cacheEntry.getValue());
    }

    private void logError(final String articleNumber, final String errorMsg) {
        logger.error(errorMsg + articleNumber);
    }

    private List<PriceHierarchy> createPriceHierarchy(final Payload.Price priceMessage, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        String nodeId = priceMessage.getNodeID();
        priceHierarchy.setNodeId(priceMessage.getNodeID());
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

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = priceByCurrencies.stream()
                .filter(this::isPricedUom)
                .map(uom -> createPriceByUnitOfPrice(uom, activeUom, reconciliationData, isCatchweightProduct))
                .filter(this::isPriceByUnitOfPriceWithPriceInfos)
                .collect(Collectors.toList());

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        priceHierarchies.add(priceHierarchy);
        return priceHierarchies;
    }

    private PriceByUnitOfPrice createPriceByUnitOfPrice(final PriceEnums.UnitOfPrice uom, final String activeUom, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(uom);

        final boolean active = uom.toString().equalsIgnoreCase(activeUom);
        priceByUnitOfPrice.setActive(active);

        final List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyList(uom, reconciliationData, isCatchweightProduct);

        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);

        return priceByUnitOfPrice;
    }

    private List<PriceByCurrency> createPriceByCurrencyList(final UnitOfPrice uom, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final List<String> currencies = getCurrenciesFromUom(uom);
        final List<PriceByCurrency> priceByCurrencyList = currencies.stream().map(currency -> createPriceByCurrency(currency, uom, reconciliationData, isCatchweightProduct)).collect(Collectors.toList());
        return priceByCurrencyList;
    }

    private List<String> getCurrenciesFromUom(final UnitOfPrice uom) {
        final List<String> currencies = new ArrayList<>();

        final List<? extends PriceCondition> conditions = uom.getConditions();
        if (conditions != null) {
            currencies.addAll(conditions.stream()
                    .map(condition -> condition.getConditionValues())
                    .flatMap(List::stream)
                    .map(value -> value.getCurrencyKey())
                    .distinct()
                    .collect(Collectors.toList())
            );
        }
        return currencies;
    }

    private PriceByCurrency createPriceByCurrency(final String currency, final UnitOfPrice uom, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);

        final List<PriceInfo> priceInfoList = createPriceInfo(currency, uom, reconciliationData, isCatchweightProduct);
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

    private List<PriceInfo> createPriceInfo(final Payload.PriceByCurrency priceByCurrency, final String currency, final UnitOfPrice uom, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final List<PriceInfo> priceInfoList = new ArrayList<>();
        boolean markdownIndicator = false;

        List<Payload.PriceInfo> priceInfos = priceByCurrency.getPriceInfoList();
        try {
            if (priceInfos != null) {
                for (final Payload.PriceInfo priceInfoMsg : priceInfos) {
                    List<? extends PriceConditionValue> conditionValues = condition.getConditionValues();
                    List<? extends PriceConditionValue> conditionValuesForCurrency = conditionValues.stream()
                            .filter(conditionValue -> conditionValue.getCurrencyKey().equals(currency))
                            .collect(Collectors.toList());
                    for (final PriceConditionValue conditionValue : conditionValuesForCurrency) {
                        PriceInfo priceInfo = new PriceInfo();
                        priceInfo.setConditionTypeSap(PriceEnumUtil.parseConditionTypeSap(priceInfoMsg.getConditionType().toString()));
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
                        if (isCatchweightProduct && uom.getUom().equals(PriceEnums.UnitOfPrice.KGM.value())) {
                            priceInfo = setAverageAmountForCatchweightProduct(uom, conditionValue, priceInfo);
                        }
                        priceInfoList.add(priceInfo);
                    }
                }
            } else {
                logger.warn("No price conditions found for unit of measure: " + uom.getUom());
            }
        } catch (Exception exception) {
            throw new RuntimeException("Exception While creating price info from uomCondition : " + exception);
        }

        return priceInfoList;
    }

    private PriceInfo setAverageAmountForCatchweightProduct(final UnitOfPrice uom, final PriceConditionValue conditionValue, final PriceInfo priceInfo) {
        try {
            if (!isNullOrEmpty(conditionValue.getAmount(), uom.getUomConvNumerator(), uom.getUomConvDenominator())) {
                double amount = Double.valueOf(conditionValue.getAmount());
                double uomNum = Double.valueOf(uom.getUomConvNumerator());
                double uomDen = Double.valueOf(uom.getUomConvDenominator());
                double averageAmount = (amount / uomNum) * uomDen;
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

    protected boolean isNullOrEmpty(String... values) {

        boolean isAnyValueEmptyOrNull = false;
        for (String str : values) {
            if (str == null || str.isEmpty()) {
                isAnyValueEmptyOrNull = true;
            }
        }
        return isAnyValueEmptyOrNull;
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

    private boolean isPriceByUnitOfPriceWithPriceInfos(final PriceByUnitOfPrice priceByUnitOfPrice) {
        return priceByUnitOfPrice != null && priceByUnitOfPrice.getPriceByCurrency().stream().anyMatch(priceByCurrency -> isPriceByCurrencyWithPriceInfos(priceByCurrency));
    }

    private boolean isPriceByCurrencyWithPriceInfos(final PriceByCurrency priceByCurrency) {
        return priceByCurrency != null && (!CollectionUtils.isEmpty(priceByCurrency.getVkp0PriceInfoList()) || !CollectionUtils.isEmpty(priceByCurrency.getVka0PriceInfoList()));
    }


    private String getActiveUom(PriceEnums.UnitOfPrice baseUom, boolean isCatchweightProduct) {
        return isCatchweightProduct ? PriceEnums.UnitOfPrice.KGM.toString() : baseUom.toString();
    }

    private boolean isPricedUom(final UnitOfPrice uom) {
        final String uomName = uom.getUom();
        return uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.KGM.toString()) || uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.EA.toString()) || uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.LTR.toString());
    }

    protected PriceEnums.Level getPriceLevel(final String nodeId) {
        try {
          //  final boolean isOrganisationPriceLevel = m032Service.contains(nodeId);
            final boolean isOrganisationPriceLevel = true;
            return isOrganisationPriceLevel ? PriceEnums.Level.ORGANISATION : PriceEnums.Level.PRICELIST;
        } catch (final Exception e) {
            throw new RuntimeException("Exception While getting price level from M032 ", e);
        }
    }

    protected String getNodeId(final PricedArticle pricedArticle) throws Exception {
        final String siteNo = pricedArticle.getSiteNo();
       // return m031Service.getPriceListFromSiteRef(siteNo);
        return "";
    }



    protected LocalDate parseDate(final String date) {
        return DateUtils.parseStringIntoLocalDate(date);
    }

    protected  String getIdocNumber(final PriceMessage priceMessage) {
        return priceMessage.getIdocNumber();
    }
}
