package com.marksandspencer.processor.parser;

import com.marksandspencer.processor.component.PriceConstants;
import com.marksandspencer.processor.component.PriceEnumUtil;
import com.marksandspencer.processor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.processor.domain.kafka.I0020Message;
import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.domain.persistence.PriceByCurrency;
import com.marksandspencer.processor.domain.persistence.PriceEnums;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import com.marksandspencer.processor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
@ComponentScan(value = {"com.marksandspencer.utils"})
public class PriceExtractor {

    @Autowired
    private M031Service m031Service;

    @Autowired
    private M032Service m032Service;

    @Autowired
    private AssortmentListIndicatorConfig assortmentListIndicatorConfig;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public List<Price> parse(final I0020Message i0020Message) {
        final List<Price> priceList = new ArrayList<>();
        final List<I0020Message.AssortmentList> assortmentLists = i0020Message.getPayload().getAssortmentList();
        Instant createdTimeStamp = i0020Message.getHeader().getCreatedAt();
        String messageId = i0020Message.getHeader().getMessageId();
        for (I0020Message.AssortmentList assortmentList : assortmentLists) {
            if ((assortIndicatorListCheck(assortmentListIndicatorConfig.getAssortmentListIndicator()) || isAssortmentListIndicatorToParse(PriceEnumUtil.parseAssortmentListChangeIndicator(assortmentList.getAssortmentListChangeIndicator())))) {
                String nodeId = null;
                try {
                    nodeId = m031Service.getPriceListFromSiteRef(assortmentList.getSiteNo());
                } catch (Exception exception) {
                    throw new RuntimeException("Exception While getting priceList/nodeId from M031 ", exception);
                }
                if (nodeId != null) {
                    try {
                        Price price = createPrice(assortmentList, createdTimeStamp, nodeId, messageId);
                        if (isPriceWithPriceInfos(price)) {
                            priceList.add(price);
                        }
                    } catch (Exception exception) {
                        logger.error("Exception while creating price or setting price attributes : " + exception.getMessage());
                    }
                }
            }
        }
        return priceList;
    }


    private Price createPrice(I0020Message.AssortmentList assortmentList, final Instant createdTimeStamp, String nodeId, String messageId) {
        final Price price = new Price();
        MDC.put("productID", assortmentList.getArticleNo());
        price.setProductId(assortmentList.getArticleNo());
        price.setCreatedTimeStamp(createdTimeStamp);
        final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(assortmentList, nodeId, price.getCreatedTimeStamp(), messageId);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    private List<PriceHierarchy> createPriceHierarchy(I0020Message.AssortmentList assortmentList, String nodeId, final Instant createdTimeStamp, final String messageId) {
        final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        MDC.put("nodeId", nodeId);
        priceHierarchy.setNodeId(nodeId);

        final PriceEnums.Level priceLevel = getPriceLevel(nodeId);

        priceHierarchy.setLevel(priceLevel);
        final String baseUom = assortmentList.getBaseUom();

        final List<I0020Message.Uom> uoms = assortmentList.getUoms();

        final List<PriceInfo> priceInfoList = uoms.stream().filter(uom -> isUomMatchingBaseUom(uom, baseUom)).map(uom -> createPriceInfo(uom, createdTimeStamp, messageId)).findFirst().orElse(null);
        priceHierarchy.setPriceInfoList(priceInfoList);

        priceHierarchies.add(priceHierarchy);
        return priceHierarchies;
    }

    private PriceEnums.Level getPriceLevel(final String nodeId) {
        try {
            final boolean isOrganisationPriceLevel = m032Service.contains(nodeId);
            return isOrganisationPriceLevel ? PriceEnums.Level.ORGANISATION : PriceEnums.Level.PRICELIST;
        } catch (final Exception e) {
            throw new RuntimeException("Exception While getting price level from M032 ", e);
        }
    }

    private boolean isUomMatchingBaseUom(I0020Message.Uom uom, final String baseUom) {
        return uom.getUom().equalsIgnoreCase(baseUom);
    }

    private List<PriceInfo> createPriceInfo(I0020Message.Uom uom, final Instant createdTimeStamp, final String messageId) {
        final List<PriceInfo> priceInfoList = new ArrayList<>();
        final String unitOfPrice = uom.getUom();
        boolean markdownIndicator = false;

        List<I0020Message.Condition> uomConditions = uom.getConditions();
        try {
            if (uomConditions == null) {
                logger.warn("No uomConditions exist for product with unit of price: " + unitOfPrice);
            } else {
                for (I0020Message.Condition condition : uomConditions) {
                    final PriceInfo priceInfo = new PriceInfo();
                    priceInfo.setUnitOfPrice(PriceEnumUtil.parseUnitOfPrice(unitOfPrice));
                    priceInfo.setConditionTypeSap(PriceEnumUtil.parseConditionTypeSap(condition.getConditionType()));
                    if (condition.getMarkdownIndicator() != null) {
                        markdownIndicator = condition.getMarkdownIndicator().equalsIgnoreCase("Y");
                    }
                    priceInfo.setConditionType(PriceEnumUtil.parseConditionType(condition.getConditionType()));
                    final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
                    List<I0020Message.ConditionValue> conditionValues = condition.getConditionValues();
                    for (I0020Message.ConditionValue conditionValue : conditionValues) {
                        if (conditionValue.getCurrencyKey().equals(PriceConstants.CURRENCY_GBP)) {
                            PriceByCurrency priceByCurrency = new PriceByCurrency();
                            priceByCurrency.setAmount(new BigDecimal(conditionValue.getAmount()));
                            priceByCurrency.setCurrency(conditionValue.getCurrencyKey());
                            priceByCurrency.setUnitQty(Integer.parseInt(conditionValue.getQuantity()));
                            priceByCurrencyList.add(priceByCurrency);
                        }

                    }
                    priceInfo.setPriceByCurrencyList(priceByCurrencyList);

                    priceInfo.setValidFrom(DateUtils.parseStringIntoLocalDate(condition.getValidFromDate()));
                    priceInfo.setValidTo(DateUtils.parseStringIntoLocalDate(condition.getValidToDate()));
                    priceInfo.setLastUpdated(createdTimeStamp);
                    priceInfo.setMessageId(messageId);
                    priceInfo.setMarkdownIndicator(markdownIndicator);
                    if (priceByCurrencyList.size() > 0) {
                        priceInfoList.add(priceInfo);
                    }

                }
            }
        } catch (Exception exception) {
            throw new RuntimeException("Exception While creating price info from uomCondition : " + exception);
        }

        return priceInfoList;
    }

    /**
     /**
     * A Check if assortmentListIndicator is a flag .i.e. MODI/DIRC or default value which is null
     * @param assortmentListIndicator MODI/INIT/DIRC Flag
     * @return if assortmentListIndicator is null
     */
    private boolean assortIndicatorListCheck(List<PriceEnums.AssortmentListIndicator> assortmentListIndicator) {
        return assortmentListIndicator == null || assortmentListIndicator.isEmpty();
    }

    private boolean isAssortmentListIndicatorToParse(final PriceEnums.AssortmentListIndicator assortmentListIndicator) {
        return assortmentListIndicator == null || assortmentListIndicatorConfig.getAssortmentListIndicator().contains(assortmentListIndicator);
    }

    private boolean isPriceWithPriceInfos(final Price price) {
        return price != null && isPriceHierarchyListWithPriceInfos(price.getPriceHierarchies());
    }

    private boolean isPriceHierarchyListWithPriceInfos(final List<PriceHierarchy> priceHierarchyList) {
        return priceHierarchyList != null && priceHierarchyList.stream().anyMatch(priceHierarchy -> isPriceHierarchyWithPriceInfos(priceHierarchy));
    }

    private boolean isPriceHierarchyWithPriceInfos(final PriceHierarchy priceHierarchy) {
        return priceHierarchy != null && !CollectionUtils.isEmpty(priceHierarchy.getPriceInfoList());
    }

}


