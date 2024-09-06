package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.kafka.PricedArticle;
import com.marksandspencer.extractor.domain.persistence.Assortment;
import com.marksandspencer.extractor.domain.persistence.PriceConstants;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


@Component
public abstract class GenericPriceParser<T extends PriceMessage> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    abstract String getNodeId(final String siteNo) throws Exception;

    protected CacheLoader cacheLoader;

    @Autowired
    public GenericPriceParser(CacheLoader cacheLoader) {
        this.cacheLoader = cacheLoader;
    }


    public PriceReconciliationData parse(final T message, String topic, long offset) {
        PriceReconciliationData priceReconciliationData = new PriceReconciliationData();
        final List<? extends PricedArticle> pricedArticleList = message.getPricedArticles();
        final List<Assortment> assortmentList = new ArrayList<>();
        final int articleSize = (pricedArticleList != null ? pricedArticleList.size() : 0);
        logger.info("{} Product(s) found.", articleSize);
        priceReconciliationData.setCreatedTimeStamp(message.getCreatedAt());
        priceReconciliationData.setLastUpdatedEs(Instant.now());
        priceReconciliationData.setMessageId(message.getMessageId());
        priceReconciliationData.setIdocNumber(message.getIdocNumber());
        priceReconciliationData.setOffset(offset);
        priceReconciliationData.setTopic(topic);
        for (final PricedArticle pricedArticle : pricedArticleList) {
            Assortment assortment = new Assortment();
            String nodeId = null;
            assortment.setArticleNo(pricedArticle.getArticleNo());
            assortment.setAssortmentListType(parseAssortmentListType(pricedArticle.getAssortmentListType()));
            assortment.setSiteNo(pricedArticle.getSiteNo());
            try {
                nodeId = getNodeId(pricedArticle.getSiteNo());
            } catch (Exception exception) {
                throw new PriceRuntimeExtractorException("Exception While getting priceList/nodeId from M031 ", exception);
            }
            assortment.setNodeId(nodeId);
            assortment.setAssortmentListChangeIndicator(pricedArticle.getAssortmentListChangeIndicator());
            assortmentList.add(assortment);
        }
        priceReconciliationData.setAssortmentList(assortmentList);
        logger.info("Successfully parsed message");
        return priceReconciliationData;
    }

    public static PriceEnums.AssortmentListType parseAssortmentListType(final String assortmentListType) {
        if (StringUtils.isBlank(assortmentListType) || PriceConstants.assortmentListTypeMap.get(assortmentListType) == null) {
            return PriceEnums.AssortmentListType.NOT_DEFINED;
        }
        return PriceConstants.assortmentListTypeMap.get(assortmentListType);
    }

}
