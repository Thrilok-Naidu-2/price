package com.marksandspencer.extractor.factory.messages.retail;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.ConditionFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class I0020MessageAssembly {
	
	private static final String mainchain_siteNo = "Z200";

	private static final String outlet_siteNo = "Z205";

	private static final String UOM_EA = "EA";

	private static final String UOM_KGM = "KGM";

	private static final String UNIT_TYPE_CODE_USED_FOR_KGM = "CW";

	// just a sample value used here
	private static final String UNIT_TYPE_CODE_USED_FOR_EA = "TP";

	private static final String fullPriceConditionType = "VKP0";

	private static final String markdownPriceConditionType = "VKA0";

	private static final String fromDate = "20170509";

	private static final String toDate = "99991231";

	private static final String fullpriceAmount = "33.00";

	private static final String markdownAmount = "13.00";

	private static final String currencyKey = "GBP";

	private static final String CURRENCY_EURO = "EUR";

	private static final String quantity = "1";

	I0020MessageCreation i0020MessageCreation = new I0020MessageCreation();

	public I0020Message assembleDataForMainChain(final List<String> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition(createConditionDataForSinglePriceListwithFullPrice(), createConditionValueDataForSinglePriceListwithFullPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(UOM_EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, mainchain_siteNo, UOM_EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(Instant.now());

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataForMainChainWithMultipleCurrencies(final List<String> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition(createConditionDataForSinglePriceListwithFullPrice(), createMultipleConditionValueDataForSinglePriceListwithFullPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(UOM_EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, mainchain_siteNo, UOM_EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(Instant.now());

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataForPriceMarkDown(final List<String> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = new ArrayList<>();
		List<I0020Message.Condition> fullPriceCondition = i0020MessageCreation.createCondition(createConditionDataForSinglePriceListwithFullPrice(), createConditionValueDataForSinglePriceListwithFullPrice());
		List<I0020Message.Condition> markDownPriceCondition = i0020MessageCreation.createCondition(createConditionDataWithMarkDownPrice(), createConditionValueDataForMarkDownPrice());
		conditionList.addAll(fullPriceCondition);
		conditionList.addAll(markDownPriceCondition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(UOM_EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, mainchain_siteNo, UOM_EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);
		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(Instant.now());

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataForOutlet(final List<String> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = new ArrayList<>();
		List<I0020Message.Condition> fullPriceCondition = i0020MessageCreation.createCondition(createConditionDataForSinglePriceListwithFullPrice(), createConditionValueDataForSinglePriceListwithFullPrice());
		List<I0020Message.Condition> markDownPriceCondition = i0020MessageCreation.createCondition(createConditionDataWithMarkDownPrice(), createConditionValueDataForMarkDownPrice());
		conditionList.addAll(fullPriceCondition);
		conditionList.addAll(markDownPriceCondition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(UOM_EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, outlet_siteNo, UOM_EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(Instant.now());
		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataWithKgmPrices(final List<String> assortmentListChangeIndicator) {
//		final List<I0020Message.Condition> conditionList = i0020MessageCreation.createCondition();
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice();
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(UOM_KGM, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, mainchain_siteNo, UOM_KGM, UNIT_TYPE_CODE_USED_FOR_KGM, uomList, assortmentListChangeIndicator.get(0));

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(PriceValues.CREATED_TIMESTAMP);

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataWithEaPrices(final List<String> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice();
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(UOM_EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, mainchain_siteNo, UOM_EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(PriceValues.CREATED_TIMESTAMP);

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleDataWithKgmPricesAndBaseUomIsEa(final List<String> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice();
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(UOM_EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, mainchain_siteNo, UOM_KGM, UNIT_TYPE_CODE_USED_FOR_KGM, uomList, assortmentListChangeIndicator.get(0));

		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(PriceValues.CREATED_TIMESTAMP);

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
		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(conditionData);

		return conditionDataList;
	}

	private List<Map<String, String>> createConditionValueDataForSinglePriceListwithFullPrice() {
		final Map<String, String> conditionValueData = new HashMap();
		conditionValueData.put("amount", fullpriceAmount);
		conditionValueData.put("currencyKey", currencyKey);
		conditionValueData.put("quantity", quantity);

		final List<Map<String, String>> conditionValueDataList = new ArrayList<>();
		conditionValueDataList.add(conditionValueData);

		return conditionValueDataList;
	}

	private List<Map<String, String>> createMultipleConditionValueDataForSinglePriceListwithFullPrice() {
		final Map<String, String> conditionValueData = new HashMap();
		conditionValueData.put("amount", fullpriceAmount);
		conditionValueData.put("currencyKey", currencyKey);
		conditionValueData.put("quantity", quantity);

		final Map<String, String> conditionValueData1 = new HashMap();
		conditionValueData1.put("amount", fullpriceAmount);
		conditionValueData1.put("currencyKey", CURRENCY_EURO);
		conditionValueData1.put("quantity", quantity);


		final List<Map<String, String>> conditionValueDataList = new ArrayList<>();
		conditionValueDataList.add(conditionValueData);
		//conditionValueDataList.add(conditionValueData1);
		return conditionValueDataList;
	}

	private List<Map<String, String>>  createConditionDataWithMarkDownPrice() {
		final Map<String, String> markdownPriceConditionData = new HashMap();
		markdownPriceConditionData.put("conditionType", markdownPriceConditionType);
		markdownPriceConditionData.put("fromDate", fromDate);
		markdownPriceConditionData.put("toDate", toDate);
		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(markdownPriceConditionData);
		return conditionDataList;
	}

	private List<Map<String, String>> createConditionValueDataForMarkDownPrice() {
		final Map<String, String> conditionValueData = new HashMap();
		conditionValueData.put("amount", markdownAmount);
		conditionValueData.put("currencyKey", currencyKey);
		conditionValueData.put("quantity", quantity);

		final List<Map<String, String>> conditionValueDataList = new ArrayList<>();
		conditionValueDataList.add(conditionValueData);

		return conditionValueDataList;
	}

}
