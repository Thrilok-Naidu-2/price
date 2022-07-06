package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Assortment;
import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class FilteredPriceEventFactory {

    public static FilteredPriceEvents buildFilteredPriceEvents() {
        FilteredPriceEvents filteredPriceEvents = new FilteredPriceEvents();

        List<Assortment> assortmentList = new ArrayList<>();
        assortmentList.add(getAssortment(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.NO_ACTIVE_UOM));
        filteredPriceEvents.setAssortmentList(assortmentList);
        filteredPriceEvents.setMessageId(PriceValues.MESSAGE_ID);
        filteredPriceEvents.setIdocNumber(PriceValues.IDOC_NUMBER);
        filteredPriceEvents.setTopic(PriceValues.I0020_TOPIC);
        filteredPriceEvents.setLastUpdatedSource(PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS));
        return filteredPriceEvents;

    }

    public static FilteredPriceEvents buildFilteredPriceEventsForEmptyPriceInfo() {
        FilteredPriceEvents filteredPriceEvents = new FilteredPriceEvents();
        List<Assortment> assortmentList = new ArrayList<>();
        assortmentList.add(getAssortment(PriceValues.ARTICLE_NUMBER, PriceValues.PRODUCT_MISSING_PRICE_INFO));
        filteredPriceEvents.setAssortmentList(assortmentList);
        filteredPriceEvents.setMessageId(PriceValues.MESSAGE_ID);
        filteredPriceEvents.setIdocNumber(PriceValues.IDOC_NUMBER);
        filteredPriceEvents.setTopic(PriceValues.I0020_TOPIC);
        filteredPriceEvents.setLastUpdatedSource(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
        return filteredPriceEvents;

    }

    public static FilteredPriceEvents buildFilteredPriceForMultipleEmptyPriceInfo() {
        FilteredPriceEvents filteredPriceEvents = new FilteredPriceEvents();

        List<Assortment> assortmentList = new ArrayList<>();
        assortmentList.add((getAssortment(PriceValues.ARTICLE_NUMBER, PriceValues.PRODUCT_MISSING_PRICE_INFO)));
        assortmentList.add((getAssortment(PriceValues.ARTICLE_NUMBER1, PriceValues.PRODUCT_MISSING_PRICE_INFO)));

        filteredPriceEvents.setAssortmentList(assortmentList);
        filteredPriceEvents.setMessageId(PriceValues.MESSAGE_ID);
        filteredPriceEvents.setIdocNumber(PriceValues.IDOC_NUMBER);
        filteredPriceEvents.setTopic(PriceValues.I0020_TOPIC);
        filteredPriceEvents.setLastUpdatedSource(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
        return filteredPriceEvents;

    }

    private static Assortment getAssortment(String productId, String filteredReason) {
        Assortment assortment = new Assortment();
        assortment.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        assortment.setFilteredReason(filteredReason);
        assortment.setSiteNo(PriceValues.SITE_REFERENCE_ORGANISATION);
        assortment.setArticleNo(productId);
        assortment.setNodeId(PriceValues.NODE_ID_ORGANISATION);
        return assortment;
    }


}
