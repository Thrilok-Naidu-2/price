package com.marksandspencer.extractor.factory.messages.assembler.retail;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.ConditionFactory;
import org.apache.commons.collections4.ListUtils;

import java.util.Arrays;
import java.util.List;

public class I0020MessageAssembly {

    private static final PriceEnums.UnitTypeCode UNIT_TYPE_CODE_USED_FOR_KGM = PriceEnums.UnitTypeCode.CW;

    private static final PriceEnums.UnitTypeCode UNIT_TYPE_CODE_USED_FOR_EA = PriceEnums.UnitTypeCode.SL;

    private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";

    I0020MessageCreation i0020MessageCreation = new I0020MessageCreation();

    private I0020Message buildI0020Message(final String priceList, final List<I0020Message.AssortmentList> assortmentList) {
        final I0020Message.Payload payload = buildPayload(assortmentList);
        final I0020Message.Header header = buildHeader(priceList);

        final I0020Message i0020Message = new I0020Message();
        i0020Message.setHeader(header);
        i0020Message.setPayload(payload);
        return i0020Message;
    }

    public I0020Message assembleOrganisationData() {
        final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assemblePriceListDataWithDeactivatedTpr() {

        final I0020Message.Condition fullPriceCondition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2019_STRING, PriceValues.END_OF_TIME_STRING);
        final I0020Message.Condition deactivatedTprCondition = ConditionFactory.createConditionForDeactivationInd(PriceValues.START_OF_2019_STRING, PriceValues.END_OF_2019_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(fullPriceCondition, deactivatedTprCondition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_PRICE_LIST, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_PRICE_LIST, assortmentList);
    }

    public I0020Message assembleOrganisationDataWithMultipleCurrencies() {
        final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPriceWithMultipleCurrencies(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assembleDataWithFullPriceAndMarkdown() {
        final I0020Message.Condition markdownCondition = ConditionFactory.createConditionForMarkdownPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_2018_STRING);
        final I0020Message.Condition fullPriceCondition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2019_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(markdownCondition, fullPriceCondition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_PRICE_LIST, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_PRICE_LIST, assortmentList);
    }

    public I0020Message assemblePriceListData() {
        final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));

        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_PRICE_LIST, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_PRICE_LIST, assortmentList);
    }

    public I0020Message assembleDataWithKgmPrices() {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.KGM, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.KGM, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assembleDataWithKgmPricesWithBaseUomEaForNonCatchweightProduct() {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.KGM, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assembleDataWithKgmPricesWithBaseUomAsEaForCatchweightProduct() {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUomForCatchweightProduct(PriceEnums.UnitOfPrice.KGM, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assembleDataForNotDefinedAveragePrice() {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUomWithSomeNullValuesForCatchweightProduct(PriceEnums.UnitOfPrice.KGM, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assembleDataForNotDefinedAveragePriceWithEmptyValues() {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUomWithSomeEmptyValuesForCatchweightProduct(PriceEnums.UnitOfPrice.KGM, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assembleDataWithEaPrices() {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }



    public I0020Message assembleDataWithInactiveEaPrices() {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUomForCatchweightProduct(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.KGM,
                uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assembleDataWithKgmAndEaPrices(String articleNumber) {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> kgmUomList = i0020MessageCreation.createUomForCatchweightProduct(PriceEnums.UnitOfPrice.KGM, conditionList);
        final List<I0020Message.Uom> eaUomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.Uom> uomList = ListUtils.union(kgmUomList, eaUomList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(articleNumber, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA,
                 uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    }

    public I0020Message assembleDataForPriceList(final String priceList) {
        final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        return buildI0020Message(priceList, assortmentList);
    }

    private I0020Message.Payload buildPayload(final List<I0020Message.AssortmentList> assortmentList) {
        final I0020Message.Payload payload = new I0020Message.Payload();
        payload.setAssortmentList(assortmentList);

        return payload;
    }

    private I0020Message.Header buildHeader(final String priceList) {
        final I0020Message.Header header = new I0020Message.Header();
        header.setCreatedAt(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
        header.setMessageId(MESSAGE_ID);
        final I0020Message.IntegrationExtension integrationExtension = buildIntegrationExtension(priceList);
        header.setIntegrationExtension(integrationExtension);

        return header;
    }

    private I0020Message.IntegrationExtension buildIntegrationExtension(final String priceList) {
        final I0020Message.IntegrationExtension integrationExtension = new I0020Message.IntegrationExtension();
        integrationExtension.setReceiverPartnerNum(priceList);
        integrationExtension.setIdocNum(PriceValues.IDOC_NUMBER);
        return integrationExtension;
    }

    public I0020Message assembleDataWithLtrPrices() {
        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.LTR, conditionList);
        final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.LTR, uomList);

        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);

    }

}
