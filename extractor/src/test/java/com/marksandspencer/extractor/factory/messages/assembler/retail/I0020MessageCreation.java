package com.marksandspencer.extractor.factory.messages.assembler.retail;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;

import java.util.ArrayList;
import java.util.List;


public class I0020MessageCreation {

	public List<I0020Message.Uom>  createUom(final PriceEnums.UnitOfPrice uom, final List<I0020Message.Condition> conditionList) {
		final List<I0020Message.Uom> uomList = new ArrayList<>();
		final I0020Message.Uom uoms = new I0020Message.Uom();
		uoms.setUom(uom.toString());
		uoms.setConditions(conditionList);
		uomList.add(uoms);
		return uomList;
	}

	public List<I0020Message.AssortmentList> createAssortmentList(final String articleNo,
																  final String siteNo,
																  final PriceEnums.UnitOfPrice baseUom,
																  final PriceEnums.UnitTypeCode unitTypeCode,
																  final List<I0020Message.Uom> uomList,
																  final PriceEnums.AssortmentListIndicator assortmentListChangeIndicator) {
		final List<I0020Message.AssortmentList> assortmentLists = new ArrayList<>();
		final I0020Message.AssortmentList assortmentList = new I0020Message.AssortmentList();
		assortmentList.setArticleNo(articleNo);
		assortmentList.setSiteNo(siteNo);
		assortmentList.setBaseUom(baseUom.toString());
		assortmentList.setUnitTypeCode(unitTypeCode.toString());
		assortmentList.setUoms(uomList);
		assortmentList.setAssortmentListChangeIndicator(assortmentListChangeIndicator.toString());
		assortmentLists.add(assortmentList);
		return assortmentLists;
	}

}
