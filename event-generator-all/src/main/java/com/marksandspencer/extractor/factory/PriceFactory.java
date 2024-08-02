package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.PriceByCurrency;
import com.marksandspencer.extractor.domain.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.PriceEnums;
import com.marksandspencer.extractor.domain.PriceHierarchy;
import com.marksandspencer.extractor.domain.PriceInfo;
import com.marksandspencer.extractor.domain.ReconciliationData;
import com.marksandspencer.extractor.domain.event.Price;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PriceFactory {

    private PriceFactory() {
        /*constructor*/
    }

    private static final String DEFAULT_PRODUCT_ID = "1234";

    public static final Instant createdTS = getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    public static final String MESSAGE_ID = "f9549a97909011e880d400001a7619bc";

    public static Price getDefaultPrice() {
        return PriceFactory.getPrice(DEFAULT_PRODUCT_ID);
    }


    private static Price getPrice(final String productId) {
        final Price price = new Price();
        price.setProductId(productId);
        return price;
    }


    public static com.marksandspencer.extractor.domain.Price getPriceRepoDataTest2() {
        com.marksandspencer.extractor.domain.Price price = new com.marksandspencer.extractor.domain.Price();
        price.setProductId("000000022555310010");
        price.setCreatedTimeStamp(createdTS);
        price.setLastUpdatedNodeId("1000");
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.ORGANISATION, "1000");
        priceHierarchy1.setPriceByUnitOfPriceList(createPriceByUnitOfPrice("EUR", "0000004421785141"));
        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy1);
        price.setPriceHierarchies(Arrays.asList(priceHierarchy1));
        return price;
    }

    public static com.marksandspencer.extractor.domain.Price getPriceRepoDataTest3() {
        com.marksandspencer.extractor.domain.Price price = new com.marksandspencer.extractor.domain.Price();
        price.setProductId("000000060597310010");
        price.setCreatedTimeStamp(getInstantForDateTime("10.01.2023 02:15:32", "dd.MM.yyyy HH:mm:ss"));
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setLastUpdatedNodeId("11");
        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.ORGANISATION, "1000");
        priceHierarchy1.setPriceByUnitOfPriceList(createPriceByUnitOfPrice("GBP", "0000004540191127"));
        priceHierarchies.add(priceHierarchy1);
        final PriceHierarchy priceHierarchy2 = createPriceHierarchy(PriceEnums.Level.PRICELIST, "23");
        priceHierarchy2.setPriceByUnitOfPriceList(createPriceByUnitOfPrice("EUR", "0000004540198903"));
        priceHierarchies.add(priceHierarchy2);
        final PriceHierarchy priceHierarchy3 = createPriceHierarchy(PriceEnums.Level.PRICELIST, "25");
        priceHierarchy3.setPriceByUnitOfPriceList(createPriceByUnitOfPrice("EUR", "0000004540201991"));
        priceHierarchies.add(priceHierarchy3);
        final PriceHierarchy priceHierarchy4 = createPriceHierarchy(PriceEnums.Level.PRICELIST, "11");
        priceHierarchy4.setPriceByUnitOfPriceList(createPriceByUnitOfPrice("GBP", "0000004540238531"));
        priceHierarchies.add(priceHierarchy4);
        price.setPriceHierarchies(Arrays.asList(priceHierarchy1, priceHierarchy2, priceHierarchy3, priceHierarchy4));
        return price;
    }

    private static PriceHierarchy createPriceHierarchy(PriceEnums.Level level, String nodeId) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setLevel(level);
        priceHierarchy.setNodeId(nodeId);
        priceHierarchy.setLastUpdated(createdTS);
        return priceHierarchy;
    }

    private static List<PriceByUnitOfPrice> createPriceByUnitOfPrice(String currency, String idoc) {
        PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
        priceByUnitOfPrice.setPriceByCurrency(createPriceByCurrencyList(currency, idoc));
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }


    private static List<PriceByCurrency> createPriceByCurrencyList(String currency, String idoc) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setPriceInfoList(Arrays.asList(createMergedPriceInfoList(idoc)));
        priceByCurrency.setCurrency(currency);
        return Arrays.asList(priceByCurrency);
    }


    private static PriceInfo createMergedPriceInfoList(String idoc) {
        //Setting up the generic values for these fields irrespective of the actual test input as we don't assert these filed values
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("1000");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2018-10-12"));
        priceInfo.setValidTo(LocalDate.parse("2020-11-12"));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setReconciliationData(createReconciliationData(idoc));
        return priceInfo;
    }

    private static ReconciliationData createReconciliationData(String idoc) {
        //Except Idoc Setting up the generic values for LastUpdated and MessageId irrespective of the actual test input as we don't assert these filed values
        final ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setIdocNumber(idoc);
        reconciliationData.setLastUpdated(createdTS);
        reconciliationData.setMessageId(MESSAGE_ID);
        return reconciliationData;
    }

    public static Instant getInstantForDateTime(String dateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        TemporalAccessor temporalAccessor = formatter.parse(dateTime);
        LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }
}