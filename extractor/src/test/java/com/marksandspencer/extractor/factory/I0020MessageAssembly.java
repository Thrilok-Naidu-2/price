package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.kafka.I0020Message;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class I0020MessageAssembly {

	private static final String articleNo = "10010001";

	private static final String mainchain_siteNo = "Z200";

	private static final String outlet_siteNo = "Z205";

	private static final String baseUom = "EA";

	private static final String fullPriceConditionType = "VKP0";

	private static final String markdownPriceConditionType = "VKA0";

	private static final String fromDate = "20170509";

	private static final String toDate = "99991231";

	private static final String fullpriceAmount = "33.00";

	private static final String markdownAmount = "13.00";

	private static final String currencyKey = "GBP";

	private static final String quantity = "1";

	I0020MessageCreation i0020MessageCreation = new I0020MessageCreation();

	public I0020Message assembleDataForMainChain(final String assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition(createConditionDataForSinglePriceListwithFullPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(baseUom, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(articleNo, mainchain_siteNo, baseUom, uomList, assortmentListChangeIndicator);

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(Instant.now());

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataForPriceMarkDown(final String assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition(createConditionDataWithFullPriceAndMarkDownPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(baseUom, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(articleNo, mainchain_siteNo, baseUom, uomList, assortmentListChangeIndicator);

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);
		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(Instant.now());

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataForOutlet(final String assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition(createConditionDataWithFullPriceAndMarkDownPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(baseUom, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(articleNo, outlet_siteNo, baseUom, uomList, assortmentListChangeIndicator);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(Instant.now());
		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	private List<Map<String, String>> createConditionDataForSinglePriceListwithFullPrice() {
		final Map<String, String> conditionData = new HashMap();
		conditionData.put("conditionType", fullPriceConditionType);
		conditionData.put("fromDate", fromDate);
		conditionData.put("toDate", toDate);
		conditionData.put("amount", fullpriceAmount);
		conditionData.put("currencyKey", currencyKey);
		conditionData.put("quantity", quantity);

		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(conditionData);

		return conditionDataList;
	}

	private List<Map<String, String>> createConditionDataWithFullPriceAndMarkDownPrice() {
		final Map<String, String> fullPriceConditionData = new HashMap();
		fullPriceConditionData.put("conditionType", fullPriceConditionType);
		fullPriceConditionData.put("fromDate", fromDate);
		fullPriceConditionData.put("toDate", toDate);
		fullPriceConditionData.put("amount", fullpriceAmount);
		fullPriceConditionData.put("currencyKey", currencyKey);
		fullPriceConditionData.put("quantity", quantity);

		final Map<String, String> markdownPriceConditionData = new HashMap();
		markdownPriceConditionData.put("conditionType", markdownPriceConditionType);
		markdownPriceConditionData.put("fromDate", fromDate);
		markdownPriceConditionData.put("toDate", toDate);
		markdownPriceConditionData.put("amount", markdownAmount);
		markdownPriceConditionData.put("currencyKey", currencyKey);
		markdownPriceConditionData.put("quantity", quantity);

		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(fullPriceConditionData);
		conditionDataList.add(markdownPriceConditionData);
		return conditionDataList;
	}

}
