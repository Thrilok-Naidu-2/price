package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.kafka.PricedArticle;
import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.domain.persistence.Assortment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;


import java.util.ArrayList;
import java.util.List;


@Component
public abstract class GenericPriceParser<T extends PriceMessage> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());


	public PriceReconciliationData parse(final T message, String topic, long offset) {
		PriceReconciliationData priceReconciliationData = new PriceReconciliationData();
		final List<? extends PricedArticle> pricedArticleList = message.getPricedArticles();
		final List<Assortment> assortmentList = new ArrayList<>();
		final int articleSize = (pricedArticleList != null ? pricedArticleList.size() : 0);
		logger.info(articleSize + " Product(s) found.");
		priceReconciliationData.setCreatedTimeStamp(message.getCreatedAt());
		priceReconciliationData.setMessageId(message.getMessageId());
		priceReconciliationData.setIdocNumber( message.getIdocNumber());
		priceReconciliationData.setOffset(offset);
		priceReconciliationData.setTopic(topic);
		for (final PricedArticle pricedArticle : pricedArticleList) {
			Assortment assortment = new Assortment();
			assortment.setArticleNo(pricedArticle.getArticleNo());
			assortment.setSiteNo(pricedArticle.getSiteNo());
			assortment.setAssortmentListChangeIndicator(pricedArticle.getAssortmentListChangeIndicator());
		    assortmentList.add(assortment);
		}
		priceReconciliationData.setAssortmentList(assortmentList);
		logger.info("Successfully parsed message");
		return priceReconciliationData;
	}




	private void logError(final String articleNumber, final String errorMsg) {
		logger.error(errorMsg + articleNumber);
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
