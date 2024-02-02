package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.price.Assortment;
import com.marksandspencer.extractor.domain.persistence.price.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.price.PriceReconciliationData;
import com.marksandspencer.extractor.domain.projection.FilteredEventsQueryResultSet;
import io.confluent.ksql.api.client.KsqlObject;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PriceEventReconDataFactory {

    private PriceEventReconDataFactory() {}

    private static final String TEST_IDOC1 = "0000001261206817";

    private static final String TEST_IDOC1_PDT1 = "000000000021055026";

    private static final String TEST_IDOC1_PDT2 = "000000000060053252";

    private static final String TEST_IDOC1_PDT3 = "000000000020001212";

    private static final List<String> IDOC1_PDT_IDS = new ArrayList<>(List.of(TEST_IDOC1_PDT1, TEST_IDOC1_PDT2, TEST_IDOC1_PDT3));

    private static final List<String> TEST_IDOC1_MISSING_PDTS = new ArrayList<>(List.of(TEST_IDOC1_PDT2, TEST_IDOC1_PDT3));

    private static String TEST_IDOC2 = "0000001261206888";

    private static final String TEST_IDOC2_PDT1 = "000000000060053252";

    private static final String TEST_IDOC2_PDT2 = "000000000021055026";

    private static final String TEST_IDOC2_PDT3 = "000000000020001212";


    private static final List<String> IDOC2_PDT_IDS = new ArrayList<>(List.of(TEST_IDOC2_PDT1, TEST_IDOC2_PDT2, TEST_IDOC2_PDT3));

    private static final List<String> TEST_IDOC2_MISSING_PDTS = new ArrayList<>(List.of(TEST_IDOC2_PDT3));

    private static final String TEST_NODE_ID = "12";

    private static final PriceEnums.AssortmentListType TEST_ASSORTMENT_LIST_TYPE = PriceEnums.AssortmentListType.Foods;

    public static final String PRICE_IDOC = "IDOC";

    public static final String PRODUCT_ID = "PRODUCTID";

    public static final Instant lastUpdated = Instant.now().truncatedTo(ChronoUnit.DAYS);

    public static PriceReconciliationData createReconciliationData(String idoc, List<String> productIds, String nodeId, PriceEnums.AssortmentListType assortmentListType) {
        PriceReconciliationData priceReconciliationData = new PriceReconciliationData();
        priceReconciliationData.setIdocNumber(idoc);
        priceReconciliationData.setAssortmentList(getAssortmentList(productIds, nodeId, assortmentListType));
        priceReconciliationData.setMessageId("807877a855cd11e9a8ea00001a7619ba");
        priceReconciliationData.setCreatedTimeStamp(lastUpdated);
        return priceReconciliationData;
    }

    private static List<Assortment> getAssortmentList(List<String> productIds, String nodeId, PriceEnums.AssortmentListType assortmentListType) {
        List<Assortment> assortmentList = new ArrayList<>();
        productIds.forEach(p -> {
            Assortment assortment = new Assortment();
            assortment.setArticleNo(p);
            assortment.setNodeId(nodeId);
            assortment.setAssortmentListType(assortmentListType);
            assortmentList.add(assortment);
        });
        return assortmentList;
    }

    public static Set<FilteredEventsQueryResultSet> getExpectedMissingEvents() {
        Set<FilteredEventsQueryResultSet> missingEvents = new HashSet<>();
        List<FilteredEventsQueryResultSet> missingEvents1 = createMissingEventData(TEST_IDOC1, TEST_IDOC1_MISSING_PDTS);
        List<FilteredEventsQueryResultSet> missingEvents2 = createMissingEventData(TEST_IDOC2, TEST_IDOC2_MISSING_PDTS);
        missingEvents.addAll(missingEvents1);
        missingEvents.addAll(missingEvents2);
        return missingEvents;
    }

    private static List<FilteredEventsQueryResultSet> createMissingEventData(String testIdoc, List<String> testIdocMissingPdts) {
        List<FilteredEventsQueryResultSet> missingEvents = new ArrayList<>();
        testIdocMissingPdts.forEach(p -> {
            FilteredEventsQueryResultSet missingEvent = new FilteredEventsQueryResultSet();
            missingEvent.setProductId(p);
            missingEvent.setIdocNumber(testIdoc);
            missingEvent.setNodeId(TEST_NODE_ID);
            missingEvent.setLastUpdated(lastUpdated);
            missingEvents.add(missingEvent);
        });
        return missingEvents;
    }

    public static List<KsqlObject> getStreamData() {
        return Arrays.asList(
                new KsqlObject().put(PRICE_IDOC, TEST_IDOC1)
                        .put(PRODUCT_ID, TEST_IDOC1_PDT1),
                new KsqlObject().put(PRICE_IDOC, TEST_IDOC2)
                        .put(PRODUCT_ID, TEST_IDOC2_PDT1),
                new KsqlObject().put(PRICE_IDOC, TEST_IDOC2)
                        .put(PRODUCT_ID, TEST_IDOC2_PDT2));
    }

    public static List<PriceReconciliationData> getPriceReconData() {
        PriceReconciliationData testPrice1 = createReconciliationData(TEST_IDOC1, IDOC1_PDT_IDS, TEST_NODE_ID, TEST_ASSORTMENT_LIST_TYPE);
        PriceReconciliationData testPrice2 = createReconciliationData(TEST_IDOC2, IDOC2_PDT_IDS, TEST_NODE_ID, TEST_ASSORTMENT_LIST_TYPE);
        return new ArrayList<>(List.of(testPrice1, testPrice2));
    }
}
