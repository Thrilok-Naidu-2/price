package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.kafka.I0020Message;

import java.time.LocalDateTime;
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

	private static final String todate = "99991231";

	private static final String fullpriceAmount = "33.00";

	private static final String markdownAmount = "13.00";

	private static final String currencyKey = "GBP";

	I0020MessageCreation i0020MessageCreation = new I0020MessageCreation();

	public I0020Message assembleDataForMainChain() {
		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition(createConditionDataForSinglePriceListwithFullPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom("EA", conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(articleNo, mainchain_siteNo, baseUom, uomList);

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(LocalDateTime.now());

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataForPriceMarkDown() {
		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition(createConditionDataWithFullPriceAndMarkDownPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom("EA", conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(articleNo, mainchain_siteNo, baseUom, uomList);

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);
		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(LocalDateTime.now());

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataForOutlet() {
		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition(createConditionDataWithFullPriceAndMarkDownPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom("EA", conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(articleNo, outlet_siteNo, baseUom, uomList);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(LocalDateTime.now());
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
		conditionData.put("toDate", todate);
		conditionData.put("amount", fullpriceAmount);
		conditionData.put("currencyKey", currencyKey);

		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(conditionData);

		return conditionDataList;
	}

	private List<Map<String, String>>  createConditionDataWithFullPriceAndMarkDownPrice() {
		final Map<String, String> fullPriceConditionData = new HashMap();
		fullPriceConditionData.put("conditionType", fullPriceConditionType);
		fullPriceConditionData.put("fromDate", fromDate);
		fullPriceConditionData.put("toDate", todate);
		fullPriceConditionData.put("amount", fullpriceAmount);
		fullPriceConditionData.put("currencyKey", currencyKey);

		final Map<String, String> markdownPriceConditionData = new HashMap();
		markdownPriceConditionData.put("conditionType", markdownPriceConditionType);
		markdownPriceConditionData.put("fromDate", fromDate);
		markdownPriceConditionData.put("toDate", todate);
		markdownPriceConditionData.put("amount", markdownAmount);
		markdownPriceConditionData.put("currencyKey", currencyKey);

		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(fullPriceConditionData);
		conditionDataList.add(markdownPriceConditionData);
		return conditionDataList;
	}

}
