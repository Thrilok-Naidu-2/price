package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.kafka.I0036Message;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class I0036MessageCreation {


	private static final String ARTICLE_NO = "10010001";

	private static final String MAINCHAIN_SITENO = "Z541";

	private static final String OUTLET_SITENO = "Z205";

	private static final String BASE_UOM = "EA";

	private static final String FULL_PRICE_CONDITION_TYPE = "VKP0";

	private static final String MARK_DOWN_PRICE_CONDITION_TYPE = "VKA0";

	private static final String FROM_DATE = "20170509";

	private static final String TO_DATE = "99991231";

	private static final String FULL_PRICE_AMT = "33.00";

	private static final String MARK_DOWN_AMT = "13.00";

	private static final String CURRENCY_GBP = "GBP";

	private static final String CURRENCY_EURO = "EUR";

	private static final String QUANTITY = "1";

	public static List<I0036Message.Condition> createFullPriceCondition() {
		return createCondition(createConditionDataForSinglePriceListWithFullPrice(), createConditionValueDataForSinglePriceListWithFullPrice());
	}

	public static List<I0036Message.Condition> createMarkDownPriceCondition() {
		return createCondition(createConditionDataWithMarkDownPrice(), createConditionValueDataForMarkDownPrice());

	}

	public static List<I0036Message.Condition> createFullPriceWithMultipleConditions() {
		return createCondition(createConditionDataForSinglePriceListWithFullPrice(), createMultipleConditionValueDataForSinglePriceListWithFullPrice());
	}

	private static List<I0036Message.Condition> createCondition(final List<Map<String, String>> conditions, final List<Map<String, String>> conditionValues) {
		final List<I0036Message.Condition> conditionList = new ArrayList<>();
		for (Map<String, String> values: conditions) {
			final I0036Message.Condition condition = new I0036Message.Condition();
			condition.setConditionType(values.get("conditionType"));
			condition.setValidFromDate(values.get("fromDate"));
			condition.setValidToDate(values.get("toDate"));
			condition.setConditionValues(createConditionValues(conditionValues));
			conditionList.add(condition);
		}
		return conditionList;
	}

	private static List<I0036Message.ConditionValue> createConditionValues(final List<Map<String, String>> conditionValues) {
		final List<I0036Message.ConditionValue> conditionValueList = new ArrayList<>();
		for (Map<String, String> values: conditionValues) {
			final I0036Message.ConditionValue conditionValue = new I0036Message.ConditionValue();
			conditionValue.setAmount(values.get("amount"));
			conditionValue.setCurrencyKey(values.get("currencyKey"));
			conditionValue.setQuantity(values.get("quantity"));
			conditionValueList.add(conditionValue);
		}
		return conditionValueList;
	}

	public static List<I0036Message.Uom>  createUom(final List<I0036Message.Condition> conditionList) {
		final List<I0036Message.Uom> uomList = new ArrayList<>();
		final I0036Message.Uom uoms = new I0036Message.Uom();
		uoms.setUom(BASE_UOM);
		uoms.setConditions(conditionList);
		uomList.add(uoms);
		return uomList;
	}

	/*public List<I0020Message.Uom> createMultipleUom(final List<String> uomList, final Map<String, List<I0020Message.Condition>> conditionMap) {
		final List<I0020Message.Uom> uomMessageList = new ArrayList<>();
		for (String uom: uomList) {
			final I0020Message.Uom uoms = new I0020Message.Uom();
			uoms.setUom(uom);
			uoms.setConditions(conditionMap.get(uom));
			uomMessageList.add(uoms);
		}
		return uomMessageList;
	}*/

	public static List<I0036Message.AssortmentList> createAssortmentList(final List<I0036Message.Uom> uomList) {
		final List<I0036Message.AssortmentList> assortmentLists = new ArrayList<>();
		final I0036Message.AssortmentList assortmentList = new I0036Message.AssortmentList();
		assortmentList.setArticleNo(ARTICLE_NO);
		assortmentList.setSiteNo(MAINCHAIN_SITENO);
		assortmentList.setBaseUom(BASE_UOM);
		assortmentList.setUoms(uomList);
		assortmentLists.add(assortmentList);
		return assortmentLists;
	}

	private static List<Map<String, String>> createConditionDataForSinglePriceListWithFullPrice() {
		final Map<String, String> conditionData = new HashMap();
		conditionData.put("conditionType", FULL_PRICE_CONDITION_TYPE);
		conditionData.put("fromDate", FROM_DATE);
		conditionData.put("toDate", TO_DATE);
		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(conditionData);

		return conditionDataList;
	}

	private static List<Map<String, String>> createConditionValueDataForSinglePriceListWithFullPrice() {
		final Map<String, String> conditionValueData = createConditionValueData(FULL_PRICE_AMT, CURRENCY_GBP, QUANTITY);

		final List<Map<String, String>> conditionValueDataList = new ArrayList<>();
		conditionValueDataList.add(conditionValueData);

		return conditionValueDataList;
	}

	public static List<Map<String, String>> createMultipleConditionValueDataForSinglePriceListWithFullPrice() {
		final Map<String, String> conditionValueData = createConditionValueData(FULL_PRICE_AMT, CURRENCY_GBP, QUANTITY);
		final Map<String, String> conditionValueData1 = createConditionValueData(FULL_PRICE_AMT, CURRENCY_EURO, QUANTITY);
		final List<Map<String, String>> conditionValueDataList = new ArrayList<>();
		conditionValueDataList.add(conditionValueData);
		conditionValueDataList.add(conditionValueData1);
		return conditionValueDataList;
	}

	private static List<Map<String, String>>  createConditionDataWithMarkDownPrice() {
		final Map<String, String> markdownPriceConditionData = new HashMap();
		markdownPriceConditionData.put("conditionType", MARK_DOWN_PRICE_CONDITION_TYPE);
		markdownPriceConditionData.put("fromDate", FROM_DATE);
		markdownPriceConditionData.put("toDate", TO_DATE);
		final List<Map<String, String>> conditionDataList = new ArrayList<>();
		conditionDataList.add(markdownPriceConditionData);
		return conditionDataList;
	}

	private static List<Map<String, String>> createConditionValueDataForMarkDownPrice() {
		final Map<String, String> conditionValueData = createConditionValueData(MARK_DOWN_AMT, CURRENCY_GBP, QUANTITY);
		final List<Map<String, String>> conditionValueDataList = new ArrayList<>();
		conditionValueDataList.add(conditionValueData);

		return conditionValueDataList;
	}

	private static Map<String, String> createConditionValueData(String amount, String currencyKey, String quantity) {
		final Map<String, String> conditionValueData = new HashMap();
		conditionValueData.put("amount", amount);
		conditionValueData.put("currencyKey", currencyKey);
		conditionValueData.put("quantity", quantity);
		return conditionValueData;
	}

}
