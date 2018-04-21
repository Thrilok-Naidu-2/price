package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.component.PriceConstants;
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
                            Price price = createPrice(pricedArticle, createdTimeStamp, nodeId, messageId);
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

    private Price createPrice(final PricedArticle pricedArticle, final Instant createdTimeStamp, final String nodeId, final String messageId) {
        final Price price = new Price();
        MDC.put("productID", pricedArticle.getArticleNo());
        price.setProductId(pricedArticle.getArticleNo());
        price.setCreatedTimeStamp(createdTimeStamp);
        final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(pricedArticle, nodeId, createdTimeStamp, messageId);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    private List<PriceHierarchy> createPriceHierarchy(PricedArticle pricedArticle, String nodeId, final Instant createdTimeStamp, final String messageId) {
        final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        MDC.put("nodeId", nodeId);
        priceHierarchy.setNodeId(nodeId);

        final PriceEnums.Level priceLevel = getPriceLevel(nodeId);

        priceHierarchy.setLevel(priceLevel);
        final String baseUom = pricedArticle.getBaseUom();

        final List<? extends UnitOfPrice> uoms = pricedArticle.getUoms();

        final String activeUom = getActiveUom(pricedArticle);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = uoms.stream()
                .filter(this::isPricedUom)
                .map(uom -> createPriceByUnitOfPrice(uom, activeUom, createdTimeStamp, messageId))
                .collect(Collectors.toList());

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        priceHierarchies.add(priceHierarchy);
        return priceHierarchies;
    }

    private PriceByUnitOfPrice createPriceByUnitOfPrice(final UnitOfPrice uom, final String activeUom, final Instant createdTimeStamp, final String messageId) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(PriceEnumUtil.parseUnitOfPrice(uom.getUom()));

        final boolean active = uom.getUom().equalsIgnoreCase(activeUom);
        priceByUnitOfPrice.setActive(active);

        final List<PriceInfo> priceInfoList = createPriceInfo(uom, createdTimeStamp, messageId);
        priceByUnitOfPrice.setPriceInfoList(priceInfoList);

        return priceByUnitOfPrice;
    }

    private List<PriceInfo> createPriceInfo(final UnitOfPrice uom, final Instant createdTimeStamp, final String messageId) {
        final List<PriceInfo> priceInfoList = new ArrayList<>();
        boolean markdownIndicator = false;

        List<? extends PriceCondition> uomConditions = uom.getConditions();
        try {
            if (uomConditions != null) {
                for (final PriceCondition condition : uomConditions) {
                    final PriceInfo priceInfo = new PriceInfo();
                    priceInfo.setConditionTypeSap(PriceEnumUtil.parseConditionTypeSap(condition.getConditionType()));
                    if (condition.getMarkdownIndicator() != null) {
                        markdownIndicator = condition.getMarkdownIndicator().equalsIgnoreCase("Y");
                    }
                    priceInfo.setConditionType(PriceEnumUtil.parseConditionType(condition.getConditionType()));
                    final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
                    List<? extends PriceConditionValue> conditionValues = condition.getConditionValues();
                    for (PriceConditionValue conditionValue : conditionValues) {
                        if (conditionValue.getCurrencyKey().equals(PriceConstants.CURRENCY_GBP)) {
                            PriceByCurrency priceByCurrency = new PriceByCurrency();
                            priceByCurrency.setAmount(new BigDecimal(conditionValue.getAmount()));
                            priceByCurrency.setCurrency(conditionValue.getCurrencyKey());
                            priceByCurrency.setUnitQty(Integer.parseInt(conditionValue.getQuantity()));
                            priceByCurrencyList.add(priceByCurrency);
                        }

                    }

                    priceInfo.setPriceByCurrencyList(priceByCurrencyList);

                    priceInfo.setValidFrom(parseDate(condition.getValidFromDate()));
                    priceInfo.setValidTo(parseDate(condition.getValidToDate()));
                    priceInfo.setLastUpdated(createdTimeStamp);
                    priceInfo.setMessageId(messageId);
                    priceInfo.setMarkdownIndicator(markdownIndicator);
                    if (priceByCurrencyList.size() > 0) {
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
        return priceByUnitOfPrice != null && !CollectionUtils.isEmpty(priceByUnitOfPrice.getPriceInfoList());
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
}
