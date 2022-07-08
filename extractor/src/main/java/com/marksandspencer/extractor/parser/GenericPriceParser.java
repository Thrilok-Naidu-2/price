package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.component.PriceConstants;
import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.PriceCondition;
import com.marksandspencer.extractor.domain.kafka.PriceConditionValue;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.kafka.PricedArticle;
import com.marksandspencer.extractor.domain.kafka.UnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.Assortment;
import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;

import com.marksandspencer.extractor.processor.FilteredPriceEventUpdateProcessor;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.ProductCatchweightCache;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public abstract class GenericPriceParser<T extends BasePriceMessage> implements BaseGenericPriceParser<T> {

    public static final String PRODUCT_MISSING_PRICE_INFO = "Product missing price info";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String NO_ACTIVE_UOM = "No active uom";

    protected CacheLoader cacheLoader;

    @Autowired
    private FilteredPriceEventUpdateProcessor filteredPriceEventUpdateProcessor;

    @Value("${shouldSaveFilteredPrices}")
    private boolean shouldSaveFilteredPrices;

    @Autowired
    public GenericPriceParser(CacheLoader cacheLoader, FilteredPriceEventUpdateProcessor filteredPriceEventUpdateProcessor) {
        this.cacheLoader = cacheLoader;
        this.filteredPriceEventUpdateProcessor = filteredPriceEventUpdateProcessor;
    }

    public List<Price> parse(T message, String topic, long offset) {
        final List<Price> priceList = new ArrayList<>();
        final List<? extends PricedArticle> pricedArticleList = message.getPricedArticles();
        final int articleSize = (pricedArticleList != null ? pricedArticleList.size() : 0);
        int priceMissingProductsCount = 0;
        logger.info(articleSize + " Product(s) found.");

        Instant createdTimeStamp = message.getCreatedAt();
        String messageId = message.getMessageId();
        String iDocNumber = message.getIdocNumber();
        final List<Assortment> assortmentList = new ArrayList<>();
        FilteredPriceEvents filteredPriceEvents = new FilteredPriceEvents();
        filteredPriceEvents.setIdocNumber(iDocNumber);
        filteredPriceEvents.setLastUpdatedEs(Instant.now());
        filteredPriceEvents.setLastUpdatedSource(createdTimeStamp);
        filteredPriceEvents.setMessageId(messageId);
        filteredPriceEvents.setOffset(offset);
        filteredPriceEvents.setTopic(topic);
        for (final PricedArticle pricedArticle : pricedArticleList) {
            String nodeId = null;
            try {
                nodeId = getNodeId(pricedArticle.getSiteNo());
            } catch (Exception exception) {
                throw new RuntimeException("Exception While getting priceList/nodeId from M031 ", exception);
            }
            if (nodeId != null) {
                try {
                    ReconciliationData reconciliationData = new ReconciliationData();
                    reconciliationData.setLastUpdated(createdTimeStamp);
                    reconciliationData.setMessageId(messageId);
                    reconciliationData.setIdocNumber(iDocNumber);
                    Price price = createPrice(pricedArticle, nodeId, reconciliationData, assortmentList);
                    if (isPriceWithPriceInfos(price)) {
                        //check if there is no active uom :

                        final List<PriceByUnitOfPrice> filteredUnitOfPriceList = price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
                        if (filteredUnitOfPriceList.isEmpty()) {
                            logger.info(NO_ACTIVE_UOM);
                            Assortment assortment = new Assortment();
                            assortment.setNodeId(nodeId);
                            assortment.setArticleNo(pricedArticle.getArticleNo());
                            assortment.setFilteredReason(NO_ACTIVE_UOM);
                            assortment.setAssortmentListType(price.getAssortmentListType());
                            assortment.setSiteNo(pricedArticle.getSiteNo());
                            assortmentList.add(assortment);
                        }
                        priceList.add(price);
                    } else {
                        logger.warn(PRODUCT_MISSING_PRICE_INFO + " [" + (++priceMissingProductsCount) + "] : productId= " + price.getProductId());

                        Assortment assortment = new Assortment();
                        assortment.setNodeId(nodeId);
                        assortment.setArticleNo(price.getProductId());
                        assortment.setFilteredReason(PRODUCT_MISSING_PRICE_INFO);
                        assortment.setSiteNo(pricedArticle.getSiteNo());
                        assortment.setAssortmentListType(price.getAssortmentListType());
                        assortmentList.add(assortment);
                    }

                } catch (Exception exception) {
                    logger.error("Exception while creating price or setting price attributes : " + exception.getMessage());
                }
            }
        }
        logger.info("assortmentList Size " + assortmentList.size());
        filteredPriceEvents.setAssortmentList(assortmentList);
        System.out.println("shouldSaveFilteredPrices" + shouldSaveFilteredPrices);
        if (!assortmentList.isEmpty() && shouldSaveFilteredPrices) {
            System.out.println("Matches both conditions");
            filteredPriceEventUpdateProcessor.saveFilteredPriceEventsData(filteredPriceEvents);
        }

        return priceList;
    }

    private Price createPrice(final PricedArticle pricedArticle, final String nodeId, final ReconciliationData reconciliationData, List<Assortment> assortmentList) {
        final Price price = new Price();
        MDC.put("productID", pricedArticle.getArticleNo());
        price.setProductId(pricedArticle.getArticleNo());
        price.setCreatedTimeStamp(reconciliationData.getLastUpdated());
        price.setLastUpdatedNodeId(nodeId);
        logger.info("LastUpdatedNodeId set as:{} at createPrice", price.getLastUpdatedNodeId());
        if (pricedArticle.getAssortmentListType() != null) {
            price.setAssortmentListType(PriceEnumUtil.parseAssortmentListType(pricedArticle.getAssortmentListType()));
        }
        boolean isCatchweightProduct = isCatchWeight(pricedArticle.getArticleNo());
        final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(pricedArticle, nodeId, reconciliationData, isCatchweightProduct, assortmentList);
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

    private List<PriceHierarchy> createPriceHierarchy(PricedArticle pricedArticle, String nodeId, final ReconciliationData reconciliationData, boolean isCatchweightProduct, List<Assortment> assortmentList) {
        final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        MDC.put("nodeId", nodeId);
        priceHierarchy.setNodeId(nodeId);
        priceHierarchy.setLastUpdated(reconciliationData.getLastUpdated());

        final PriceEnums.Level priceLevel = getPriceLevel(nodeId);


        if (priceLevel == PriceEnums.Level.STORE) {
            String sapSiteCode = StringUtils.right(pricedArticle.getSiteNo(), 4);
            priceHierarchy.setSapSiteCode(sapSiteCode);
        }

        priceHierarchy.setLevel(priceLevel);

        final String baseUom = pricedArticle.getBaseUom();

        final List<? extends UnitOfPrice> uoms = pricedArticle.getUoms();


        final String activeUom = getActiveUom(pricedArticle, isCatchweightProduct);
//        logger.info("active uom " + activeUom);
        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = uoms.stream()
                .filter(this::isPricedUom)
                .map(uom -> createPriceByUnitOfPrice(uom, activeUom, reconciliationData, isCatchweightProduct))
                .filter(this::isPriceByUnitOfPriceWithPriceInfos)
                .collect(Collectors.toList());
//        logger.info("active uom after" + activeUom);
//
//        final List<PriceByUnitOfPrice> filteredUnitOfPriceList = priceByUnitOfPriceList.stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
//       logger.info("filteredUnitOfPriceList "+ filteredUnitOfPriceList);
//        if (filteredUnitOfPriceList.isEmpty()) {
//            logger.info(NO_ACTIVE_UOM);
//            Assortment assortment = new Assortment();
//            assortment.setNodeId(nodeId);
//            assortment.setArticleNo(pricedArticle.getArticleNo());
//            assortment.setFilteredReason(NO_ACTIVE_UOM);
//            assortment.setSiteNo(pricedArticle.getSiteNo());
//            assortmentList.add(assortment);
//        }
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        priceHierarchies.add(priceHierarchy);
        return priceHierarchies;
    }

    private PriceByUnitOfPrice createPriceByUnitOfPrice(final UnitOfPrice uom, final String activeUom, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(PriceEnumUtil.parseUnitOfPrice(uom.getUom()));

        final boolean active = uom.getUom().equalsIgnoreCase(activeUom);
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
        List<PriceInfo> vka0PriceInfoList = priceInfoList.stream().filter(priceInfo -> !isPromotionDeactivated(priceInfo) && priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKA0)).collect(Collectors.toList());
        List<PriceInfo> zmspPriceInfoList = priceInfoList.stream().filter(priceInfo -> priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.ZMSP)).collect(Collectors.toList());

        List<PriceInfo> dectivatedTprPriceInfoList = priceInfoList.stream().filter(priceInfo -> isPromotionDeactivated(priceInfo)).collect(Collectors.toList());

        if (!zmspPriceInfoList.isEmpty()) {
            priceByCurrency.setVkp0PriceInfoList(zmspPriceInfoList);
            priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
        } else {
            priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);
            priceByCurrency.setVkp0PriceInfoList(vkp0PriceInfoList);
        }
        if (dectivatedTprPriceInfoList == null) {
            dectivatedTprPriceInfoList = new ArrayList<>();
        }
        priceByCurrency.setDeactivatedTprList(dectivatedTprPriceInfoList);
        logger.info("DeactivatedTpr list size while parsing " + dectivatedTprPriceInfoList.size());
        return priceByCurrency;
    }

    private boolean isPromotionDeactivated(PriceInfo priceInfo) {
        return priceInfo.getPromotionDeactivationIndicator() != null && priceInfo.getPromotionDeactivationIndicator().equals(PriceConstants.PROMOTION_DEACTIVATION_IND);
    }

    private List<PriceInfo> createPriceInfo(final String currency, final UnitOfPrice uom, final ReconciliationData reconciliationData, boolean isCatchweightProduct) {
        final List<PriceInfo> priceInfoList = new ArrayList<>();
        boolean markdownIndicator = false;
        List<? extends PriceCondition> uomConditions = uom.getConditions();
        try {
            if (uomConditions != null) {
                for (final PriceCondition condition : uomConditions) {
                    List<? extends PriceConditionValue> conditionValues = condition.getConditionValues();
                    List<? extends PriceConditionValue> conditionValuesForCurrency = conditionValues.stream()
                            .filter(conditionValue -> conditionValue.getCurrencyKey().equals(currency))
                            .collect(Collectors.toList());
                    for (final PriceConditionValue conditionValue : conditionValuesForCurrency) {
                        PriceInfo priceInfo = new PriceInfo();
                        priceInfo.setConditionTypeSap(PriceEnumUtil.parseConditionTypeSap(condition.getConditionType()));
                        if (condition.getMarkdownIndicator() != null) {
                            markdownIndicator = condition.getMarkdownIndicator().equalsIgnoreCase("Y");
                        }
                        priceInfo.setConditionType(PriceEnumUtil.parseConditionType(condition.getConditionType()));
                        priceInfo.setAmount(new BigDecimal(conditionValue.getAmount()));
                        priceInfo.setUnitQty(Integer.parseInt(conditionValue.getQuantity()));
                        priceInfo.setValidFrom(parseDate(condition.getValidFromDate()));
                        priceInfo.setValidTo(parseDate(condition.getValidToDate()));
                        priceInfo.setReconciliationData(reconciliationData);
                        priceInfo.setMarkdownIndicator(markdownIndicator);
                        priceInfo.setPromotion(condition.getPromotion());
                        priceInfo.setPromotionDescription(condition.getPromotionDescription());
                        priceInfo.setPromotionDeactivationIndicator(condition.getPromotionDeactivationIndicator());
                        priceInfo.setTprType(condition.getTprType());
                        if (priceInfo.getConditionType().equals(PriceEnums.ConditionType.TPR) && (priceInfo.getPromotion() == null || priceInfo.getPromotion().isEmpty())) {
                            logger.warn("Product " + MDC.get("productID") + " has a promotion without promotion ID for node ID " + MDC.get("nodeId") + " in the idoc " + MDC.get("iDocNumber"));
                        }
                        priceInfo.setTprDescription(condition.getTprDescription());
                        if (isCatchweightProduct && uom.getUom().equals(PriceEnums.UnitOfPrice.KGM.value())) {
                            priceInfo = setAverageAmountForCatchweightProduct(uom, conditionValue, priceInfo);
                        }
                        String foodsLastRetailPriceStr = conditionValue.getFoodsLastRetailPrice();
                        if (foodsLastRetailPriceStr != null) {
                            priceInfo.setFoodsLastRetailPrice(new BigDecimal(foodsLastRetailPriceStr));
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
                double amount = Double.parseDouble(conditionValue.getAmount());
                double uomNum = Double.parseDouble(uom.getUomConvNumerator());
                double uomDen = Double.parseDouble(uom.getUomConvDenominator());
                double averageAmount = (amount / uomNum) * uomDen;
                BigDecimal roundedAmount = BigDecimal.valueOf(averageAmount).setScale(2, RoundingMode.HALF_EVEN);
                priceInfo.setAverageAmount(roundedAmount.toString());
            } else {
                priceInfo.setAverageAmount(PriceEnums.NOT_DEFINED);
                logger.warn("Unable to calculate average amount as one or more of the inputs has null or empty value");
            }
        } catch (Exception exception) {
            throw new RuntimeException("Exception While setting average amount : " + exception);
        }
        return priceInfo;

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
        return priceByCurrency != null && (!CollectionUtils.isEmpty(priceByCurrency.getVkp0PriceInfoList()) || !CollectionUtils.isEmpty(priceByCurrency.getVka0PriceInfoList()) || !CollectionUtils.isEmpty(priceByCurrency.getDeactivatedTprList()));
    }

    abstract PriceEnums.Level getPriceLevel(final String nodeId);

    private String getActiveUom(PricedArticle pricedArticle, boolean isCatchweightProduct) {
        return isCatchweightProduct ? PriceEnums.UnitOfPrice.KGM.toString() : pricedArticle.getBaseUom();
    }

    private boolean isPricedUom(final UnitOfPrice uom) {
        final String uomName = uom.getUom();
        return uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.KGM.toString()) || uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.EA.toString()) || uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.LTR.toString());
    }

    abstract String getNodeId(final String siteNo) throws Exception;

    abstract LocalDate parseDate(final String date);

    abstract String getIdocNumber(final PriceMessage priceMessage);
}
