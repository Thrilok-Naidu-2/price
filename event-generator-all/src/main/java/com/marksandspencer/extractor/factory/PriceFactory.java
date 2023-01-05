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

    private static final String DEFAULT_PRODUCT_ID = "1234";

    public static final Instant createdTS = getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    public static final String idocNumber = "0000004421785141";

    public static final String messageId = "f9549a97909011e880d400001a7619bc";

    public static Price getDefaultPrice() {
        return PriceFactory.getPrice(DEFAULT_PRODUCT_ID);
    }


    private static Price getPrice(final String productId) {
        final Price price = new Price();
        price.setProductId(productId);
        return price;
    }


    public static com.marksandspencer.extractor.domain.Price getPriceRepoData() {
        com.marksandspencer.extractor.domain.Price price = new com.marksandspencer.extractor.domain.Price();
        price.setProductId("000000022555310010");
        price.setCreatedTimeStamp(createdTS);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPrice();
        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.ORGANISATION, "1000");
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy1);
        final PriceHierarchy priceHierarchy2 = createPriceHierarchy(PriceEnums.Level.PRICELIST, "10");
        priceHierarchy2.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        priceHierarchies.add(priceHierarchy2);
        price.setPriceHierarchies(Arrays.asList(priceHierarchy1, priceHierarchy2));
        return price;
    }

    private static PriceHierarchy createPriceHierarchy(PriceEnums.Level level, String nodeId) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setLevel(level);
        priceHierarchy.setNodeId(nodeId);
        priceHierarchy.setLastUpdated(createdTS);
        return priceHierarchy;
    }

    private static List<PriceByUnitOfPrice> createPriceByUnitOfPrice() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice =  new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
        priceByUnitOfPrice.setPriceByCurrency(createPriceByCurrencyList());
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }


    private static List<PriceByCurrency> createPriceByCurrencyList() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setPriceInfoList(Arrays.asList(createMergedPriceInfoList()));
        priceByCurrency.setCurrency("EUR");
        return Arrays.asList(priceByCurrency);
    }


    private static PriceInfo createMergedPriceInfoList() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("1000");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2018-10-12"));
        priceInfo.setValidTo(LocalDate.parse("2020-11-12"));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setReconciliationData(createReconciliationData());
        return priceInfo;
    }

    private static ReconciliationData createReconciliationData() {
        final ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setIdocNumber(idocNumber);
        reconciliationData.setLastUpdated(createdTS);
        reconciliationData.setMessageId(messageId);
        return  reconciliationData;
    }

    public static Instant getInstantForDateTime(String dateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        TemporalAccessor temporalAccessor = formatter.parse(dateTime);
        LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }
}