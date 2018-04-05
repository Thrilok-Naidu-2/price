package com.marksandspencer.extractor.factory.messages.assembler.store;


import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class I0165MessageAssembly {

	private static final String articleNo = "10010001";

	private static final String storeSiteNo = "0000002148";

	private static final String baseUom = "EA";

	I0165MessageCreation i0165MessageCreation = new I0165MessageCreation();

	private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";


	public I0165Message assembleData(final List<String> assortmentListChangeIndicator) {
		final List<I0165Message.Promotion> promotion = i0165MessageCreation.createPromotionList(createPromotionData());
		final List<I0165Message.Uom> uomList = i0165MessageCreation.createUom(baseUom, promotion);
		final List<I0165Message.Article> articleList =  i0165MessageCreation.createArticleList(PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_STORE, Constant.EA, uomList, assortmentListChangeIndicator.get(0));

		final I0165Message.Pricing pricing = new I0165Message.Pricing();
		pricing.setArticles(articleList);

		final I0165Message.Payload payload = new I0165Message.Payload();
		payload.setPricing(pricing);

		final I0165Message.Header header = new I0165Message.Header();
		header.setCreatedAt(PriceValues.CREATED_TIMESTAMP);
		header.setMessageId(PriceValues.MESSAGE_ID_STORE);
		final I0165Message i0165Message = new I0165Message();
		i0165Message.setHeader(header);
		i0165Message.setPayload(payload);

		return i0165Message;
	}

	public I0165Message assembleDataForMultipleCurrencies(final List<String> assortmentListChangeIndicator) {
		final List<I0165Message.Promotion> promotion = i0165MessageCreation.createPromotionListForMultipleCurrencies(createPromotionData());
		final List<I0165Message.Uom> uomList = i0165MessageCreation.createUom(baseUom, promotion);
		final List<I0165Message.Article> articleList =  i0165MessageCreation.createArticleList(articleNo, storeSiteNo, baseUom, uomList, assortmentListChangeIndicator.get(0));
		final I0165Message.Pricing pricing = new I0165Message.Pricing();
		pricing.setArticles(articleList);
		final I0165Message.Payload payload = new I0165Message.Payload();
		payload.setPricing(pricing);
		final I0165Message.Header header = new I0165Message.Header();
		header.setCreatedAt(PriceValues.CREATED_TIMESTAMP);
		header.setMessageId(PriceValues.MESSAGE_ID);
		final I0165Message i0165Message = new I0165Message();
		i0165Message.setHeader(header);
		i0165Message.setPayload(payload);
		return i0165Message;
	}

	private List<Map<String, String>> createPromotionData() {
		final Map<String, String> conditionData = new HashMap();
		conditionData.put("conditionType", PriceEnums.ConditionTypeSap.VKA0.toString());
		conditionData.put("fromDate", PriceValues.VALID_FROM_STORE_ISO_DATE_STRING);
		conditionData.put("toDate", PriceValues.VALID_TO_STORE_ISO_DATE_STRING);
		conditionData.put("amount", PriceValues.AMOUNT_MARKDOWN);
		conditionData.put("currencyKey", PriceValues.CURRENCY);
		conditionData.put("quantity", PriceValues.QUANTITY);

		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(conditionData);

		return conditionDataList;
	}
}
