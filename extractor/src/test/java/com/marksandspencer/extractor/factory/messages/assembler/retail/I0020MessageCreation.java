package com.marksandspencer.extractor.factory.messages.assembler.retail;

import com.marksandspencer.extractor.domain.kafka.I0020Message;

import java.util.ArrayList;
import java.util.List;


public class I0020MessageCreation {

	public List<I0020Message.Uom>  createUom(final String uom, final List<I0020Message.Condition> conditionList) {
		final List<I0020Message.Uom> uomList = new ArrayList<>();
		final I0020Message.Uom uoms = new I0020Message.Uom();
		uoms.setUom(uom);
		uoms.setConditions(conditionList);
		uomList.add(uoms);
		return uomList;
	}

	public List<I0020Message.AssortmentList> createAssortmentList(final String articleNo, final String siteNo, final String baseUom, final String unitTypeCode, final List<I0020Message.Uom> uomList, final String assortmentListChangeIndicator) {
		final List<I0020Message.AssortmentList> assortmentLists = new ArrayList<>();
		final I0020Message.AssortmentList assortmentList = new I0020Message.AssortmentList();
		assortmentList.setArticleNo(articleNo);
		assortmentList.setSiteNo(siteNo);
		assortmentList.setBaseUom(baseUom);
		assortmentList.setUnitTypeCode(unitTypeCode);
		assortmentList.setUoms(uomList);
		assortmentList.setAssortmentListChangeIndicator(assortmentListChangeIndicator);
		assortmentLists.add(assortmentList);
		return assortmentLists;
	}

}
