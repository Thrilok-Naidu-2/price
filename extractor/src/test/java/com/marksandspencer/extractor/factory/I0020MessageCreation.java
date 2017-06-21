package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.kafka.I0020Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class I0020MessageCreation {

	public List<I0020Message.Condition> createCondition(List<Map<String,String>> conditionValue) {
		List<I0020Message.Condition> conditionList = new ArrayList<>();
		for (Map<String,String> values: conditionValue) {
			I0020Message.Condition condition = new I0020Message.Condition();
			condition.setConditionType(values.get("conditionType"));
			condition.setValidFromDate(values.get("fromDate"));
			condition.setValidToDate(values.get("toDate"));
			condition.setConditionValue(createConditionValue(values.get("amount"),values.get("currencyKey")));
			conditionList.add(condition);
		}
		return conditionList;
	}

	private I0020Message.ConditionValue createConditionValue(String amount, String currency) {
		I0020Message.ConditionValue conditionValue = new I0020Message.ConditionValue();
		conditionValue.setAmount(amount);
		conditionValue.setCurrencyKey(currency);
		return conditionValue;
	}

	public List<I0020Message.Uom>  createUOM(String uom,List<I0020Message.Condition> conditionList) {
		List<I0020Message.Uom> uomList = new ArrayList<>();
		I0020Message.Uom uoms = new I0020Message.Uom();
		uoms.setUom(uom);
		uoms.setConditions(conditionList);
		uomList.add(uoms);
		return uomList;
	}

	public List<I0020Message.Uom> createMultipleUom(List<String> uomList,Map<String,List<I0020Message.Condition>> conditionMap) {
		List<I0020Message.Uom> uomMessageList = new ArrayList<>();
		for (String uom: uomList) {
			I0020Message.Uom uoms = new I0020Message.Uom();
			uoms.setUom(uom);
			uoms.setConditions(conditionMap.get(uom));
			uomMessageList.add(uoms);
		}
		return uomMessageList;
	}

	public List<I0020Message.AssortmentList> createAssortmentList(String articleNo,String siteNo,String baseUom,List<I0020Message.Uom> uomList) {
		List<I0020Message.AssortmentList> assortmentLists = new ArrayList<>();
		I0020Message.AssortmentList assortmentList = new I0020Message.AssortmentList();
		assortmentList.setArticleNo(articleNo);
		assortmentList.setSiteNo(siteNo);
		assortmentList.setBaseUom(baseUom);
		assortmentList.setUoms(uomList);
		assortmentLists.add(assortmentList);
		return assortmentLists;
	}

}
