package com.marksandspencer.extractor.factory.messages.assembler.store;


import com.marksandspencer.extractor.domain.kafka.GenericPriceMessage;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class I0165MessageAssembly {

    private static final String articleNo = "10010001";

    private static final String storeSiteNo = "0000002148";

    private static final String PROMOTION_DESC = "Validate";

    private static final PriceEnums.UnitOfPrice baseUom = PriceEnums.UnitOfPrice.EA;

    I0165MessageCreation i0165MessageCreation = new I0165MessageCreation();

    public I0165Message assembleData() {
        final List<I0165Message.Promotion> promotion = i0165MessageCreation.createPromotionList(createPromotionData());
        final List<I0165Message.Uom> uomList = i0165MessageCreation.createUom(baseUom, promotion);
        final List<I0165Message.Article> articleList =  i0165MessageCreation.createArticleList(PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_STORE, PriceEnums.UnitOfPrice.EA, uomList);

        final I0165Message.Pricing pricing = new I0165Message.Pricing();
        pricing.setArticles(articleList);

        final I0165Message.Payload payload = new I0165Message.Payload();
        payload.setPricing(pricing);

        final I0165Message.Header header = new I0165Message.Header();
        header.setCreatedAt(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
        header.setMessageId(PriceValues.MESSAGE_ID_STORE);
        final I0165Message i0165Message = new I0165Message();
        i0165Message.setHeader(header);
        i0165Message.setPayload(payload);

        return i0165Message;
    }

    public I0165Message assembleDataForDeactivatedTpr() {
        final List<I0165Message.Promotion> promotion = i0165MessageCreation.createPromotionList(createPromotionDataForDeactivatedTpr());
        final List<I0165Message.Uom> uomList = i0165MessageCreation.createUom(baseUom, promotion);
        final List<I0165Message.Article> articleList =  i0165MessageCreation.createArticleList(PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_STORE, PriceEnums.UnitOfPrice.EA, uomList);

        final I0165Message.Pricing pricing = new I0165Message.Pricing();
        pricing.setArticles(articleList);

        final I0165Message.Payload payload = new I0165Message.Payload();
        payload.setPricing(pricing);

        final I0165Message.Header header = new I0165Message.Header();
        header.setCreatedAt(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
        header.setMessageId(PriceValues.MESSAGE_ID_STORE);
        GenericPriceMessage.IntegrationExtension integrationExtension = new GenericPriceMessage.IntegrationExtension();
        integrationExtension.setIdocNum(null);
        header.setIntegrationExtension(integrationExtension);
        final I0165Message i0165Message = new I0165Message();
        i0165Message.setHeader(header);
        i0165Message.setPayload(payload);

        return i0165Message;
    }

    public I0165Message assembleDataForAverageAmount() {
        final List<I0165Message.Promotion> promotion = i0165MessageCreation.createPromotionList(createPromotionData());
        final List<I0165Message.Uom> uomList = i0165MessageCreation.createUom(baseUom, promotion);
        final List<I0165Message.Article> articleList =  i0165MessageCreation.createArticleList(PriceValues.ARTICLE_NUMBER1, PriceValues.NODE_ID_STORE, PriceEnums.UnitOfPrice.EA, uomList);

        final I0165Message.Pricing pricing = new I0165Message.Pricing();
        pricing.setArticles(articleList);

        final I0165Message.Payload payload = new I0165Message.Payload();
        payload.setPricing(pricing);

        final I0165Message.Header header = new I0165Message.Header();
        header.setCreatedAt(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
        header.setMessageId(PriceValues.MESSAGE_ID_STORE);
        final I0165Message i0165Message = new I0165Message();
        i0165Message.setHeader(header);
        i0165Message.setPayload(payload);

        return i0165Message;
    }

    public I0165Message assembleDataForMultipleCurrencies() {
        final List<I0165Message.Promotion> promotion = i0165MessageCreation.createPromotionListForMultipleCurrencies(createPromotionData());
        final List<I0165Message.Uom> uomList = i0165MessageCreation.createUom(baseUom, promotion);
        final List<I0165Message.Article> articleList =  i0165MessageCreation.createArticleList(articleNo, storeSiteNo, baseUom, uomList);
        final I0165Message.Pricing pricing = new I0165Message.Pricing();
        pricing.setArticles(articleList);
        final I0165Message.Payload payload = new I0165Message.Payload();
        payload.setPricing(pricing);
        final I0165Message.Header header = new I0165Message.Header();
        header.setCreatedAt(PriceValues.CREATED_TIMESTAMP);
        header.setMessageId(PriceValues.MESSAGE_ID);
        final I0165Message i0165Message = new I0165Message();
        i0165Message.setHeader(header);
        i0165Message.setPayload(payload);
        return i0165Message;
    }

    private List<Map<String, String>> createPromotionData() {
        final Map<String, String> conditionData = createConditionDataForTpr();
        final List<Map<String, String>> conditionDataList = new ArrayList<>();
        conditionDataList.add(conditionData);

        return conditionDataList;
    }

    private List<Map<String, String>> createPromotionDataForDeactivatedTpr() {
        final Map<String, String> conditionData = createConditionDataForTpr();
        final Map<String, String> conditionDataDeactivatedTpr = createConditionDataForDeactivatedTpr();


        final List<Map<String, String>> conditionDataList = new ArrayList<>();
        conditionDataList.add(conditionData);
        conditionDataList.add(conditionDataDeactivatedTpr);

        return conditionDataList;
    }

    private Map<String, String> createConditionDataForTpr() {
        final Map<String, String> conditionData = new HashMap();
        conditionData.put("conditionType", PriceEnums.ConditionTypeSap.VKA0.toString());
        conditionData.put("fromDate", PriceValues.START_OF_2018_ISO_DATE_STRING);
        conditionData.put("toDate", PriceValues.END_OF_TIME_ISO_DATE_STRING);
        conditionData.put("amount", PriceValues.AMOUNT_TPR);
        conditionData.put("currencyKey", PriceValues.CURRENCY);
        conditionData.put("quantity", PriceValues.QUANTITY);
        conditionData.put("promotion", PriceValues.PROMOTION);
        conditionData.put("promotionDescription", PROMOTION_DESC);
        conditionData.put("tprType", PriceValues.TPR_TYPE);
        conditionData.put("tprDescription", PriceValues.TPR_DESC);
        return conditionData;
    }

    private Map<String, String> createConditionDataForDeactivatedTpr() {
        final Map<String, String> conditionData = new HashMap();
        conditionData.put("conditionType", PriceEnums.ConditionTypeSap.VKA0.toString());
        conditionData.put("fromDate", PriceValues.START_OF_2018_ISO_DATE_STRING);
        conditionData.put("toDate", PriceValues.END_OF_TIME_ISO_DATE_STRING);
        conditionData.put("amount", PriceValues.AMOUNT_TPR);
        conditionData.put("currencyKey", PriceValues.CURRENCY);
        conditionData.put("quantity", PriceValues.QUANTITY);
        conditionData.put("promotion", PriceValues.PROMOTION);
        conditionData.put("promotionDescription", PriceValues.PROMOTION_DESC);
        conditionData.put("tprType", PriceValues.TPR_TYPE);
        conditionData.put("tprDescription", PriceValues.TPR_DESC);
        conditionData.put("promotionDeactivationIndicator", PriceValues.PROMOTION_DEACTIVATION_IND);
        return conditionData;
    }
}
