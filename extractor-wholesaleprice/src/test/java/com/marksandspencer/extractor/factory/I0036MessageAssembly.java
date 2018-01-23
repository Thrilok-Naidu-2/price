package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.kafka.I0036Message;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class I0036MessageAssembly {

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

	I0036MessageCreation i0036MessageCreation = new I0036MessageCreation();

	public I0036Message assembleData() {
		final List<I0036Message.Condition> conditionList = i0036MessageCreation.createCondition(createConditionDataForSinglePriceListwithFullPrice());
		final List<I0036Message.Uom> uomList = i0036MessageCreation.createUom(baseUom, conditionList);
		final List<I0036Message.AssortmentList> assortmentList = i0036MessageCreation.createAssortmentList(articleNo, mainchain_siteNo, baseUom, uomList);

		final I0036Message.Payload payload = new I0036Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0036Message.Header header = new I0036Message.Header();
		header.setCreatedAt(Instant.now());

		final I0036Message i0036Message = new I0036Message();
		i0036Message.setHeader(header);
		i0036Message.setPayload(payload);
		return i0036Message;
	}

	public I0036Message assembleDataForPriceMarkDown() {
		final List<I0036Message.Condition> conditionList = i0036MessageCreation.createCondition(createConditionDataWithFullPriceAndMarkDownPrice());
		final List<I0036Message.Uom> uomList = i0036MessageCreation.createUom(baseUom, conditionList);
		final List<I0036Message.AssortmentList> assortmentList = i0036MessageCreation.createAssortmentList(articleNo, mainchain_siteNo, baseUom, uomList);

		final I0036Message.Payload payload = new I0036Message.Payload();
		payload.setAssortmentList(assortmentList);
		final I0036Message.Header header = new I0036Message.Header();
		header.setCreatedAt(Instant.now());

		final I0036Message i0036Message = new I0036Message();
		i0036Message.setHeader(header);
		i0036Message.setPayload(payload);
		return i0036Message;
	}

	public I0036Message assembleDataForOutlet() {
		final List<I0036Message.Condition> conditionList = i0036MessageCreation.createCondition(createConditionDataWithFullPriceAndMarkDownPrice());
		final List<I0036Message.Uom> uomList = i0036MessageCreation.createUom(baseUom, conditionList);
		final List<I0036Message.AssortmentList> assortmentList = i0036MessageCreation.createAssortmentList(articleNo, outlet_siteNo, baseUom, uomList);

		final I0036Message.Header header = new I0036Message.Header();
		header.setCreatedAt(Instant.now());
		final I0036Message.Payload payload = new I0036Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0036Message i0036Message = new I0036Message();
		i0036Message.setHeader(header);
		i0036Message.setPayload(payload);
		return i0036Message;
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

	private List<Map<String, String>>  createConditionDataWithFullPriceAndMarkDownPrice() {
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
