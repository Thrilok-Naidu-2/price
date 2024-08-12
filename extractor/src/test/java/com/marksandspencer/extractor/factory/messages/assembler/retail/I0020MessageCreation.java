package com.marksandspencer.extractor.factory.messages.assembler.retail;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;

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

    public List<I0020Message.Uom>  createUomForCatchweightProduct(final PriceEnums.UnitOfPrice uom, final List<I0020Message.Condition> conditionList) {
        final List<I0020Message.Uom> uomList = new ArrayList<>();
        final I0020Message.Uom uoms = new I0020Message.Uom();
        uoms.setUomConvDenominator(PriceValues.UOM_CONV_DENOMINATOR);
        uoms.setUomConvNumerator(PriceValues.UOM_CONV_NUMERATOR);
        uoms.setUom(uom.toString());
        uoms.setConditions(conditionList);
        uomList.add(uoms);
        return uomList;
    }

    public List<I0020Message.Uom>  createUomWithSomeNullValuesForCatchweightProduct(final PriceEnums.UnitOfPrice uom, final List<I0020Message.Condition> conditionList) {
        final List<I0020Message.Uom> uomList = new ArrayList<>();
        final I0020Message.Uom uoms = new I0020Message.Uom();
        uoms.setUomConvDenominator(null);
        uoms.setUomConvNumerator(PriceValues.UOM_CONV_NUMERATOR);
        uoms.setUom(uom.toString());
        uoms.setConditions(conditionList);
        uomList.add(uoms);
        return uomList;
    }

    public List<I0020Message.Uom>  createUomWithSomeEmptyValuesForCatchweightProduct(final PriceEnums.UnitOfPrice uom, final List<I0020Message.Condition> conditionList) {
        final List<I0020Message.Uom> uomList = new ArrayList<>();
        final I0020Message.Uom uoms = new I0020Message.Uom();
        uoms.setUomConvDenominator(PriceValues.UOM_CONV_NUMERATOR);
        uoms.setUomConvNumerator("");
        uoms.setUom(uom.toString());
        uoms.setConditions(conditionList);
        uomList.add(uoms);
        return uomList;
    }

    public List<I0020Message.AssortmentList> createAssortmentList(final String articleNo,
                                                                  final String siteNo,
                                                                  final PriceEnums.UnitOfPrice baseUom,
                                                                  final List<I0020Message.Uom> uomList
                                                                  ) {
        final List<I0020Message.AssortmentList> assortmentLists = new ArrayList<>();
        final I0020Message.AssortmentList assortmentList = new I0020Message.AssortmentList();
        assortmentList.setArticleNo(articleNo);
        assortmentList.setAssortmentListType(PriceValues.ASSORTMENT_LIST_TYPE_C_AND_H);
        assortmentList.setSiteNo(siteNo);
        assortmentList.setBaseUom(baseUom.toString());
        assortmentList.setUoms(uomList);
        assortmentLists.add(assortmentList);
        return assortmentLists;
    }

}
