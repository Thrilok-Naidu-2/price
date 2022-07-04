package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Assortment;
import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.ArrayList;
import java.util.List;

public class FilteredPriceEventFactory {

    public static FilteredPriceEvents buildFilteredPriceEvents() {
        FilteredPriceEvents filteredPriceEvents = new FilteredPriceEvents();
        Assortment assortment = new Assortment();
        assortment.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        assortment.setFilteredReason(PriceValues.NO_ACTIVE_UOM);
        assortment.setSiteNo(PriceValues.SITE_REFERENCE_ORGANISATION);
        assortment.setArticleNo(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
        assortment.setNodeId(PriceValues.NODE_ID_ORGANISATION);
        List<Assortment> assortmentList = new ArrayList<>();
        assortmentList.add(assortment);
        filteredPriceEvents.setAssortmentList(assortmentList);
        filteredPriceEvents.setMessageId(PriceValues.MESSAGE_ID);
        filteredPriceEvents.setIdocNumber(PriceValues.IDOC_NUMBER);
        return filteredPriceEvents;

    }

    public static FilteredPriceEvents buildFilteredPriceEventsForEmptyPriceInfo() {
        FilteredPriceEvents filteredPriceEvents = new FilteredPriceEvents();
        Assortment assortment = new Assortment();
        assortment.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        assortment.setFilteredReason(PriceValues.PRODUCT_MISSING_PRICE_INFO);
        assortment.setSiteNo(PriceValues.SITE_REFERENCE_ORGANISATION);
        assortment.setArticleNo(PriceValues.ARTICLE_NUMBER);
        assortment.setNodeId(PriceValues.NODE_ID_ORGANISATION);
        List<Assortment> assortmentList = new ArrayList<>();
        assortmentList.add(assortment);
        filteredPriceEvents.setAssortmentList(assortmentList);
        filteredPriceEvents.setMessageId(PriceValues.MESSAGE_ID);
        filteredPriceEvents.setIdocNumber(PriceValues.IDOC_NUMBER);
        return filteredPriceEvents;

    }




}
