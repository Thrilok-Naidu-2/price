package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class I0165MessageAssembly {

	private static final String articleNo = "10010001";

	private static final String storeSiteNo = "0000002148";

	private static final String outlet_siteNo = "Z205";

	private static final String markdownPriceConditionType = "VKA0";

	private static final String fromDate = "2017-05-09";

	private static final String toDate = "9999-12-31";

	private static final String markdownAmount = "13.00";

	private static final String currencyKey = "GBP";

	private static final String quantity = "1";

	private static final String baseUom = "EA";

	I0165MessageCreation i0165MessageCreation = new I0165MessageCreation();

	private static final Instant LAST_UPDATED_TIMESTAMP = InstantUtils.fromIsoDateTime("2017-05-12T07:01:13");

	private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";


	public I0165Message assembleData(final List<String> assortmentListChangeIndicator) {
		final List<I0165Message.Promotion> promotion = i0165MessageCreation.createPromotionList(createPromotionData());
		final List<I0165Message.Uom> uomList = i0165MessageCreation.createUom(baseUom, promotion);
		final List<I0165Message.Article> articleList =  i0165MessageCreation.createArticleList(articleNo, storeSiteNo, baseUom, uomList, assortmentListChangeIndicator.get(0));

		final I0165Message.Pricing pricing = new I0165Message.Pricing();
		pricing.setArticles(articleList);

		final I0165Message.Payload payload = new I0165Message.Payload();
		payload.setPricing(pricing);

		final I0165Message.Header header = new I0165Message.Header();
		header.setCreatedAt(LAST_UPDATED_TIMESTAMP);
		header.setMessageId(MESSAGE_ID);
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
		header.setCreatedAt(LAST_UPDATED_TIMESTAMP);
		header.setMessageId(MESSAGE_ID);
		final I0165Message i0165Message = new I0165Message();
		i0165Message.setHeader(header);
		i0165Message.setPayload(payload);
		return i0165Message;
	}

	private List<Map<String, String>> createPromotionData() {
		final Map<String, String> conditionData = new HashMap();
		conditionData.put("conditionType", markdownPriceConditionType);
		conditionData.put("fromDate", fromDate);
		conditionData.put("toDate", toDate);
		conditionData.put("amount", markdownAmount);
		conditionData.put("currencyKey", currencyKey);
		conditionData.put("quantity", quantity);

		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(conditionData);

		return conditionDataList;
	}
}
