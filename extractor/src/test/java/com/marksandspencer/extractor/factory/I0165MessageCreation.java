package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.kafka.I0165Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class I0165MessageCreation {

	private I0165Message.Price createPrice(final String amount, final String currency, final String quantity) {
		final I0165Message.Price price = new I0165Message.Price();
		price.setSellingPrice(amount);
		price.setConditionPricingUnit(quantity);
		price.setCurrencyCode(currency);
		return price;
	}

	public List<I0165Message.Promotion> createPromotionList(final List<Map<String, String>> promotionValue) {
		final List<I0165Message.Promotion> promotionList = new ArrayList<>();
		for (Map<String, String> values: promotionValue) {
			final I0165Message.Promotion promotion = new I0165Message.Promotion();
			promotion.setConditionType(values.get("conditionType"));
			promotion.setValidFromDate(values.get("fromDate"));
			promotion.setValidToDate(values.get("toDate"));
			promotion.setPrice(createPrice(values.get("amount"), values.get("currencyKey"), values.get("quantity")));
			promotionList.add(promotion);
		}
		return promotionList;
	}


	public List<I0165Message.Uom>  createUom(final String uom, final List<I0165Message.Promotion> promotionList) {
		final List<I0165Message.Uom> uomList = new ArrayList<>();
		final I0165Message.Uom uoms = new I0165Message.Uom();
		uoms.setStdUom(uom);
		uoms.setPromotion(promotionList);
		uomList.add(uoms);
		return uomList;
	}

	public List<I0165Message.Article> createArticleList(final String articleNo, final String siteNo, final String baseUom, final List<I0165Message.Uom> uomList) {
		final List<I0165Message.Article> assortmentLists = new ArrayList<>();
		final I0165Message.Article articleList = new I0165Message.Article();
		articleList.setArticleNo(articleNo);
		articleList.setSiteNo(siteNo);
		articleList.setBaseUom(baseUom);
		articleList.setUom(uomList);
		assortmentLists.add(articleList);
		return assortmentLists;
	}
}
