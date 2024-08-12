package com.marksandspencer.extractor.factory.messages.assembler.json;

import com.marksandspencer.extractor.domain.kafka.Etag;
import com.marksandspencer.extractor.domain.kafka.Header;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import com.marksandspencer.extractor.domain.kafka.IntegrationExtension;
import com.marksandspencer.extractor.domain.kafka.Payload;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.List;

public class I2789MessageAssembly {

    private static final PriceEnums.UnitTypeCode UNIT_TYPE_CODE_USED_FOR_KGM = PriceEnums.UnitTypeCode.CW;

    private static final PriceEnums.UnitTypeCode UNIT_TYPE_CODE_USED_FOR_EA = PriceEnums.UnitTypeCode.SL;

    private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";

    I2789MessageCreation i2789MessageCreation = new I2789MessageCreation();

    private I2789Message buildI2789Message(final Payload.Price price) {
        final Header header = buildHeader();
        final Payload payload = buildPayload(price);
        final I2789Message i2789Message = new I2789Message();
        i2789Message.setHeader(header);
        i2789Message.setPayload(payload);
        return i2789Message;
    }

    //    public I0020Message assembleOrganisationData() {
    //        final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
    //        final List<I0020Message.Uom> uomList = i2789MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
    //        final List<I0020Message.AssortmentList> assortmentList = i2789MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);
    //
    //        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    //    }
    //
    //    public I0020Message assembleOrganisationDataWithMultipleCurrencies() {
    //        final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPriceWithMultipleCurrencies(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
    //        final List<I0020Message.Uom> uomList = i2789MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
    //        final List<I0020Message.AssortmentList> assortmentList = i2789MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);
    //
    //        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    //    }
    //
    //    public I0020Message assembleDataWithFullPriceAndMarkdown() {
    //        final I0020Message.Condition markdownCondition = ConditionFactory.createConditionForMarkdownPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_2018_STRING);
    //        final I0020Message.Condition fullPriceCondition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2019_STRING, PriceValues.END_OF_TIME_STRING);
    //        final List<I0020Message.Condition> conditionList = Arrays.asList(markdownCondition, fullPriceCondition);
    //        final List<I0020Message.Uom> uomList = i2789MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
    //        final List<I0020Message.AssortmentList> assortmentList = i2789MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_PRICE_LIST, PriceEnums.UnitOfPrice.EA, uomList);
    //
    //        return buildI0020Message(PriceValues.SITE_REFERENCE_PRICE_LIST, assortmentList);
    //    }
    //
    //    public I0020Message assemblePriceListData() {
    //        final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
    //
    //        final List<I0020Message.Uom> uomList = i2789MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
    //        final List<I0020Message.AssortmentList> assortmentList = i2789MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_PRICE_LIST, PriceEnums.UnitOfPrice.EA, uomList);
    //
    //        return buildI0020Message(PriceValues.SITE_REFERENCE_PRICE_LIST, assortmentList);
    //    }
    //
    public I2789Message assembleDataWithKgmPrices() {
        //        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
        //        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
        //        final List<I0020Message.Uom> uomList = i2789MessageCreation.createUom(PriceEnums.UnitOfPrice.KGM, conditionList);
        //        final List<I0020Message.AssortmentList> assortmentList = i2789MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.KGM, uomList);

        Payload.Price price = createPrice(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION,
                PriceEnums.Level.ORGANISATION, PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.KGM, PriceValues.AMOUNT, PriceEnums.UnitOfPrice.KGM);
        return buildI2789Message(price);
    }

    public I2789Message assembleDataWithKgmPricesWithBaseUomEaForNonCatchweightProduct() {
        Payload.Price price = createPrice(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION,
                PriceEnums.Level.ORGANISATION, PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.KGM, PriceValues.AMOUNT, PriceEnums.UnitOfPrice.EA);

        return buildI2789Message(price);
    }

    public I2789Message assembleDataWithKgmPricesWithBaseUomAsEaForCatchweightProduct() {
        Payload.Price price = createForCwForSingleUom(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.SITE_REFERENCE_ORGANISATION,
                PriceEnums.Level.ORGANISATION, PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.KGM, PriceValues.AMOUNT, PriceEnums.UnitOfPrice.EA);
        return buildI2789Message(price);
    }

    //    public I0020Message assembleDataForNotDefinedAveragePrice() {
    //        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
    //        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
    //        final List<I0020Message.Uom> uomList = i2789MessageCreation.createUomWithSomeNullValuesForCatchweightProduct(PriceEnums.UnitOfPrice.KGM, conditionList);
    //        final List<I0020Message.AssortmentList> assortmentList = i2789MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);
    //
    //        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    //    }
    //
    //    public I0020Message assembleDataForNotDefinedAveragePriceWithEmptyValues() {
    //        I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
    //        final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
    //        final List<I0020Message.Uom> uomList = i2789MessageCreation.createUomWithSomeEmptyValuesForCatchweightProduct(PriceEnums.UnitOfPrice.KGM, conditionList);
    //        final List<I0020Message.AssortmentList> assortmentList = i2789MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);
    //
    //        return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
    //    }
    //
    public I2789Message assembleDataWithEaPrices() {
        Payload.Price price = createPrice(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION,
                PriceEnums.Level.ORGANISATION, PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.EA, PriceValues.AMOUNT, PriceEnums.UnitOfPrice.EA);

        return buildI2789Message(price);
    }


    public I2789Message assembleDataWithInactiveEaPrices() {
        Payload.Price price = createForCwForNonKgmBaseUom(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.SITE_REFERENCE_ORGANISATION,
                PriceEnums.Level.ORGANISATION, PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.EA, PriceValues.AMOUNT, PriceEnums.UnitOfPrice.EA);
        return buildI2789Message(price);
    }

    public I2789Message assembleDataWithKgmAndEaPrices(String articleNumber) {
        Payload.Price price = createPriceForMultipleUoms(articleNumber, PriceValues.SITE_REFERENCE_ORGANISATION,
                PriceEnums.Level.ORGANISATION, PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.LTR, PriceValues.AMOUNT);
        return buildI2789Message(price);
    }

    public I2789Message assembleDataWithKgmAndEaPricesForCatchweight(String articleNumber) {
        Payload.Price price = createPriceForMultipleUomsForCw(articleNumber, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.Level.ORGANISATION,
                PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.LTR, PriceValues.AMOUNT, PriceEnums.UnitOfPrice.KGM);
        return buildI2789Message(price);
    }

    public I2789Message assembleDataForPriceList(final String priceList) {
        //        final List<I2789Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
        //        final List<I0020Message.Uom> uomList = i2789MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
        //        final List<I0020Message.AssortmentList> assortmentList = i2789MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, uomList);

        Payload.Price price = createPrice(PriceValues.ARTICLE_NUMBER, priceList, PriceEnums.Level.PRICELIST,
                PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.EA, PriceValues.AMOUNT, PriceEnums.UnitOfPrice.EA);
        return buildI2789Message(price);
    }

    private Payload buildPayload(final Payload.Price price) {
        final Payload payload = new Payload();
        payload.setPrice(price);

        return payload;
    }

    private Header buildHeader() {
        final Header header = new Header();
        header.setCreatedTimestamp(PriceValues.CREATED_TIMESTAMP_START_OF_2018.toString());
        header.setCorrelationId(PriceValues.IDOC_NUMBER);
        header.setMessageId(MESSAGE_ID);
        return header;
    }

    private IntegrationExtension buildIntegrationExtension(final Etag priceList) {
        final IntegrationExtension integrationExtension = new IntegrationExtension();
        integrationExtension.setEtag(priceList);
        return integrationExtension;
    }

    public I2789Message assembleDataWithLtrPrices() {
        Payload.Price price = createPrice(PriceValues.ARTICLE_NUMBER1, PriceValues.SITE_REFERENCE_ORGANISATION,
                PriceEnums.Level.ORGANISATION, PriceValues.CURRENCY, PriceEnums.ConditionType.RETAIL, PriceValues.START_OF_2018_ISO_DATE_STRING, PriceValues.END_OF_TIME_ISO_DATE_STRING, PriceEnums.UnitOfPrice.LTR, PriceValues.AMOUNT, PriceEnums.UnitOfPrice.LTR);
        return buildI2789Message(price);

    }

    private Payload.Price createPrice(String article, String nodeId, PriceEnums.Level level, String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount, PriceEnums.UnitOfPrice baseUom) {
        Payload.Price price = new Payload.Price();
        price.setNodeId(nodeId);
        price.setLevel(level);
        price.setProductId(article);
        List<Payload.PriceByCurrency> priceByCurrencies = i2789MessageCreation.createPriceByCurrency(currency, conditionType, validFrom, validTo, unitOfPrice, amount);
        price.setPriceByCurrency(priceByCurrencies);
        price.setBaseTradeItemFormat(baseUom);
        return price;
    }

    private Payload.Price createPriceForCatchweightArticle(String article, String nodeId, PriceEnums.Level level, String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount, PriceEnums.UnitOfPrice baseUom) {
        Payload.Price price = new Payload.Price();
        price.setNodeId(nodeId);
        price.setLevel(level);
        price.setProductId(article);
        List<Payload.PriceByCurrency> priceByCurrencies = i2789MessageCreation.createPriceByCurrencyWithMultipleUoms(currency, conditionType, validFrom, validTo, amount);
        price.setPriceByCurrency(priceByCurrencies);
        price.setBaseTradeItemFormat(baseUom);
        price.setCatchweightType(PriceEnums.CatchweightFromSap.CW);
        return price;
    }

    private Payload.Price createForCwForSingleUom(String article, String nodeId, PriceEnums.Level level, String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount, PriceEnums.UnitOfPrice baseUom) {
        Payload.Price price = new Payload.Price();
        price.setNodeId(nodeId);
        price.setLevel(level);
        price.setProductId(article);
        List<Payload.PriceByCurrency> priceByCurrencies = i2789MessageCreation.createPriceByCurrencyForCatchweight(currency, conditionType, validFrom, validTo, unitOfPrice, amount);
        price.setPriceByCurrency(priceByCurrencies);
        price.setBaseTradeItemFormat(baseUom);
        price.setCatchweightType(PriceEnums.CatchweightFromSap.CW);
        return price;
    }

    private Payload.Price createForCwForNonKgmBaseUom(String article, String nodeId, PriceEnums.Level level, String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount, PriceEnums.UnitOfPrice baseUom) {
        Payload.Price price = new Payload.Price();
        price.setNodeId(nodeId);
        price.setLevel(level);
        price.setProductId(article);
        List<Payload.PriceByCurrency> priceByCurrencies = i2789MessageCreation.createPriceByCurrencyForCatchweightForNonKgmBaseUom(currency, conditionType, validFrom, validTo, unitOfPrice, amount);
        price.setPriceByCurrency(priceByCurrencies);
        price.setBaseTradeItemFormat(baseUom);
        price.setCatchweightType(PriceEnums.CatchweightFromSap.CW);
        return price;
    }

    private Payload.Price createPriceForMultipleUoms(String article, String nodeId, PriceEnums.Level level, String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount) {
        Payload.Price price = new Payload.Price();
        price.setNodeId(nodeId);
        price.setLevel(level);
        price.setProductId(article);
        List<Payload.PriceByCurrency> priceByCurrencies = i2789MessageCreation.createPriceByCurrencyWithMultipleUoms(currency, conditionType, validFrom, validTo, amount);
        price.setPriceByCurrency(priceByCurrencies);
        price.setBaseTradeItemFormat(PriceEnums.UnitOfPrice.EA);
        return price;
    }

    private Payload.Price createPriceForMultipleUomsForCw(String article, String nodeId, PriceEnums.Level level, String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount, PriceEnums.UnitOfPrice baseUom) {
        Payload.Price price = new Payload.Price();
        price.setNodeId(nodeId);
        price.setLevel(level);
        price.setProductId(article);
        List<Payload.PriceByCurrency> priceByCurrencies = i2789MessageCreation.createPriceByCurrencyWithMultipleUomsForCatchweight(currency, conditionType, validFrom, validTo, amount);
        price.setPriceByCurrency(priceByCurrencies);
        price.setBaseTradeItemFormat(baseUom);
        return price;
    }


}
