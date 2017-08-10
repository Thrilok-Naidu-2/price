package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.kafka.I0020Message;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class I0020MessageCreation {

	public List<I0020Message.Condition> createCondition(final List<Map<String, Object>> conditionValue) {
		final List<I0020Message.Condition> conditionList = new ArrayList<>();
		for (Map<String, Object> values: conditionValue) {
			final I0020Message.Condition condition = new I0020Message.Condition();
			condition.setConditionType((String) values.get("conditionType"));
			condition.setValidFromDate((LocalDate) values.get("fromDate"));
			condition.setValidToDate((LocalDate) values.get("toDate"));
			condition.setConditionValue(createConditionValue((String) values.get("amount"), (String) values.get("currencyKey")));
			conditionList.add(condition);
		}
		return conditionList;
	}

	private I0020Message.ConditionValue createConditionValue(final String amount, final String currency) {
		final I0020Message.ConditionValue conditionValue = new I0020Message.ConditionValue();
		conditionValue.setAmount(amount);
		conditionValue.setCurrencyKey(currency);
		return conditionValue;
	}

	public List<I0020Message.Uom>  createUom(final String uom, final List<I0020Message.Condition> conditionList) {
		final List<I0020Message.Uom> uomList = new ArrayList<>();
		final I0020Message.Uom uoms = new I0020Message.Uom();
		uoms.setUom(uom);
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

	public List<I0020Message.AssortmentList> createAssortmentList(final String articleNo, final String siteNo, final String baseUom, final List<I0020Message.Uom> uomList) {
		final List<I0020Message.AssortmentList> assortmentLists = new ArrayList<>();
		final I0020Message.AssortmentList assortmentList = new I0020Message.AssortmentList();
		assortmentList.setArticleNo(articleNo);
		assortmentList.setSiteNo(siteNo);
		assortmentList.setBaseUom(baseUom);
		assortmentList.setUoms(uomList);
		assortmentLists.add(assortmentList);
		return assortmentLists;
	}

}
