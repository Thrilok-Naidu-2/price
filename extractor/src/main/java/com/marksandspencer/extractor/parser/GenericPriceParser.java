package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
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
import net.logstash.logback.encoder.org.apache.commons.lang.StringUtils;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ComponentScan(value = {"com.marksandspencer.utils"})
public abstract class GenericPriceParser<T extends PriceMessage> {

    @Autowired
    private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public List<Price> parse(final T message) {
        final List<Price> priceList = new ArrayList<>();
        if (hasAssortmentListIndicatorsToParse()) {
            final List<? extends PricedArticle> pricedArticleList = message.getPricedArticles();
            Instant createdTimeStamp = message.getCreatedAt();
            String messageId = message.getMessageId();
            String iDocNumber = message.getIdocNumber();
            for (final PricedArticle pricedArticle : pricedArticleList) {
                if (isAssortmentListIndicatorToParse(pricedArticle.getAssortmentListChangeIndicator())) {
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
                            }
                        } catch (Exception exception) {
                            logger.error("Exception while creating price or setting price attributes : " + exception.getMessage());
                        }
                    }
                }
            }
        }
        return priceList;
    }

    private Price createPrice(final PricedArticle pricedArticle, final String nodeId, final ReconciliationData reconciliationData) {
        final Price price = new Price();
        MDC.put("productID", pricedArticle.getArticleNo());
        price.setProductId(pricedArticle.getArticleNo());
        price.setCreatedTimeStamp(reconciliationData.getLastUpdated());
        final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(pricedArticle, nodeId, reconciliationData);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    private List<PriceHierarchy> createPriceHierarchy(PricedArticle pricedArticle, String nodeId, final ReconciliationData reconciliationData) {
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

        final String activeUom = getActiveUom(pricedArticle);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = uoms.stream()
                .filter(this::isPricedUom)
                .map(uom -> createPriceByUnitOfPrice(uom, activeUom, reconciliationData))
                .filter(this::isPriceByUnitOfPriceWithPriceInfos)
                .collect(Collectors.toList());

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        priceHierarchies.add(priceHierarchy);
        return priceHierarchies;
    }

    private PriceByUnitOfPrice createPriceByUnitOfPrice(final UnitOfPrice uom, final String activeUom, final ReconciliationData reconciliationData) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(PriceEnumUtil.parseUnitOfPrice(uom.getUom()));

        final boolean active = uom.getUom().equalsIgnoreCase(activeUom);
        priceByUnitOfPrice.setActive(active);

        final List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyList(uom, reconciliationData);

        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);

        return priceByUnitOfPrice;
    }

    private List<PriceByCurrency> createPriceByCurrencyList(final UnitOfPrice uom, final ReconciliationData reconciliationData) {
        final List<String> currencies = getCurrenciesFromUom(uom);
        final List<PriceByCurrency> priceByCurrencyList = currencies.stream().map(currency -> createPriceByCurrency(currency, uom, reconciliationData)).collect(Collectors.toList());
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

    private PriceByCurrency createPriceByCurrency(final String currency, final UnitOfPrice uom, final ReconciliationData reconciliationData) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);

        final List<PriceInfo> priceInfoList = createPriceInfo(currency, uom, reconciliationData);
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

    private List<PriceInfo> createPriceInfo(final String currency, final UnitOfPrice uom, final ReconciliationData reconciliationData) {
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
                        final PriceInfo priceInfo = new PriceInfo();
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

    private boolean hasAssortmentListIndicatorsToParse() {
        final List<PriceEnums.AssortmentListIndicator> assortmentListIndicatorsToParse = assortmentListIndicatorConfig.getAssortmentListIndicator();
        return CollectionUtils.isNotEmpty(assortmentListIndicatorsToParse);
    }

    private boolean isAssortmentListIndicatorToParse(final String assortmentListIndicator) {
        final List<PriceEnums.AssortmentListIndicator> assortmentListIndicatorsToParse = assortmentListIndicatorConfig.getAssortmentListIndicator();
        final PriceEnums.AssortmentListIndicator assortmentListIndicatorEnum = PriceEnumUtil.parseAssortmentListChangeIndicator(assortmentListIndicator);
        return assortmentListIndicatorEnum.equals(PriceEnums.AssortmentListIndicator.NOT_DEFINED) || assortmentListIndicatorsToParse.contains(assortmentListIndicatorEnum);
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

    abstract PriceEnums.Level getPriceLevel(final String nodeId);

    private String getActiveUom(final PricedArticle pricedArticle) {
        return isKgmUnitType(pricedArticle.getUnitTypeCode()) ? PriceEnums.UnitOfPrice.KGM.toString() : pricedArticle.getBaseUom();
    }

    private boolean isKgmUnitType(final String unitTypeCode) {
        return PriceEnums.UnitTypeCode.CW.toString().equals(unitTypeCode);
    }

    private boolean isPricedUom(final UnitOfPrice uom) {
        final String uomName = uom.getUom();
        return uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.KGM.toString()) || uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.EA.toString());
    }

    abstract String getNodeId(final PricedArticle pricedArticle) throws Exception;

    abstract LocalDate parseDate(final String date);

    abstract String getIdocNumber(final PriceMessage priceMessage);
}
