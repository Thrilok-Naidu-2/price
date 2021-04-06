package factory;

import com.marksandspencer.extractor.domain.Barcodes;
import com.marksandspencer.extractor.domain.Colour;
import com.marksandspencer.extractor.domain.ColourDescription;
import com.marksandspencer.extractor.domain.Description;
import com.marksandspencer.extractor.domain.LegacySize;
import com.marksandspencer.extractor.domain.ProductGroups;
import com.marksandspencer.extractor.domain.Size;
import com.marksandspencer.extractor.domain.StoreDisplaySales;
import com.marksandspencer.extractor.domain.Tax;
import com.marksandspencer.extractor.domain.Version;
import com.marksandspencer.extractor.domain.enums.ProductEnums;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.Price;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.Arrays.asList;

public class ProductFactory {

    private static final String DATA = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private static final String OPERATION_TYPE = "replace";

    private static final String DEFAULT_PRODUCT_ID = "000000000060194916";

    private static final String RANGE_CODE = "Z0";

    public static final String LANGUAGE = "EN";

    public static final String IDOC_NO = "0000001973424154";

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/products/v1";

    private static final String SUBJECT = "/api/products/v1/id/";

    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.product.all";

    public static RawPriceEvent buildRawProductEvent() {

        RawPriceEvent rawProductEvent = new RawPriceEvent();
        RawPriceEvent.ClusterTime clusterTime = new RawPriceEvent.ClusterTime();
        RawPriceEvent.ClusterTimeStamp clusterTimeStamp = new RawPriceEvent.ClusterTimeStamp();
        clusterTimeStamp.setT(1612447509L);
        clusterTime.setClusterTimeStamp(clusterTimeStamp);
        rawProductEvent.setClusterTime(clusterTime);
        RawPriceEvent.DocumentKey documentKey = new RawPriceEvent.DocumentKey();
        documentKey.setId(DEFAULT_PRODUCT_ID);
        rawProductEvent.setDocumentKey(documentKey);

        Price fullDocument = buildFullDocument();
        rawProductEvent.setFullDocument(fullDocument);

        RawPriceEvent.IdData idData = new RawPriceEvent.IdData();
        idData.setData(DATA);
        rawProductEvent.setId(idData);
        rawProductEvent.setOperationType(OPERATION_TYPE);
        return rawProductEvent;
    }

    private static Price buildFullDocument() {
        final Price price = new Price();
        price.setId(DEFAULT_PRODUCT_ID);
        price.setParentProductId("000000000021200085");
        price.setLegacyProductId("06478636");
        price.setProductType(ProductEnums.ProductType.FASHION);
        price.setMerchandiseCat("A51020102");
        price.setHierarchyLevel8("F8-1123");
        price.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        price.setStatus("04");
        price.setColours(Arrays.asList(colour("BU", colourDescription("SILVER GREY", LANGUAGE))));
        price.setSize(size("", 1, "", 2));
        price.setLegacySize(legacySize(RANGE_CODE, 1, RANGE_CODE, 02));
        price.setOutletProduct("N");
        price.setOffset("50");
        price.setAssortmentListType(ProductEnums.AssortmentListType.FOODS);
        Barcodes barcodes = new Barcodes();
        barcodes.setUpc("09294639");
        price.setBarcodes(barcodes);
        List<Version> versions = new ArrayList<>(1);
        Version version = new Version();
        Version.Barcodes versionBarcodes = new Version.Barcodes();
        versionBarcodes.setUpc(asList("09294639"));
        version.setBarcodes(versionBarcodes);
        versions.add(version);
        price.setVersion(versions);
        price.setTax(new ArrayList<Tax>());

        final List<Description> productDescriptions = new ArrayList<>();
        final Description description = new Description();
        description.setTextDesc("Chocolate Cake");
        description.setTextLanguage(LANGUAGE);
        description.setTextDescType(ProductEnums.TextDescType.LONG);
        productDescriptions.add(description);
        price.setProductDescriptions(productDescriptions);
        final ProductGroups productGroups = new ProductGroups();
        productGroups.setOrder(ProductGroups.OrderType.NORMAL);
        productGroups.setHospOrderingGrpID("11223344");
        price.setGroups(productGroups);
        final StoreDisplaySales storeDisplaySales = new StoreDisplaySales();
        storeDisplaySales.setCouponAccepted(true);
        storeDisplaySales.setDisplayMethod(StoreDisplaySales.DisplayMethod.DISPLAY_PACK);
        storeDisplaySales.setServiceWarranty(false);
        storeDisplaySales.setHospStkMovementType(StoreDisplaySales.HospStkMoveType.AUTOMATIC);
        price.setStoreDisplaySales(storeDisplaySales);
        price.setSourceTransactionId(IDOC_NO);
        price.setLastUpdatedSource(1572282625000L);
        return price;
    }

    public static Size size(String primarySizeDesc, int primarySizePosition, String secondarySizeDesc, Integer secondarySizePosition) {
        return new Size(primarySizeDesc, primarySizePosition, secondarySizeDesc, secondarySizePosition);
    }

    public static LegacySize legacySize(String primarySizeRange, int primarySizeIndex, String secondarySizeRange, Integer secondarySizeIndex) {
        return new LegacySize(primarySizeRange, primarySizeIndex, secondarySizeRange, secondarySizeIndex);
    }

    public static Colour colour(String code, ColourDescription... descriptions) {
        return new Colour(ProductEnums.ColourChart.MANDS, code, asList(descriptions));
    }

    public static ColourDescription colourDescription(String description, String language) {
        return new ColourDescription(description, language);
    }

    public static PriceEvent buildProductEvent() {
        PriceEvent priceEvent = new PriceEvent();
        priceEvent.setDatacontenttype(CONTENT_TYPE);
        priceEvent.setId(DATA);
        priceEvent.setIdoc(IDOC_NO);
        priceEvent.setSource(SOURCE);
        priceEvent.setSpecversion(SPEC_VERSION);
        final Instant instant = Instant.parse("2021-02-05T17:40:36Z");
        priceEvent.setTime(instant);
        priceEvent.setType(TYPE);
        priceEvent.setSubject(SUBJECT);
        com.marksandspencer.extractor.domain.event.Price price = new com.marksandspencer.extractor.domain.event.Price();
        price.setParentProductId("000000000021200085");
        price.setLegacyProductId("06478636");
        price.setProductType(ProductEnums.ProductType.FASHION);
        price.setMerchandiseCat("A51020102");
        price.setHierarchyLevel8("F8-1123");
        price.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        price.setStatus("04");
        price.setColours(Arrays.asList(colour("BU", colourDescription("SILVER GREY", LANGUAGE))));
        price.setSize(size("", 1, "", 2));
        price.setLegacySize(legacySize(RANGE_CODE, 1, RANGE_CODE, 02));
        price.setAssortmentListType(ProductEnums.AssortmentListType.FOODS);
        Barcodes barcodes = new Barcodes();
        barcodes.setUpc("09294639");
        price.setBarcodes(barcodes);
        List<Version> versions = new ArrayList<>(1);
        Version version = new Version();
        Version.Barcodes versionBarcodes = new Version.Barcodes();
        versionBarcodes.setUpc(asList("09294639"));
        version.setBarcodes(versionBarcodes);
        versions.add(version);
        price.setVersion(versions);
        price.setTax(new ArrayList<>());

        final List<Description> productDescriptions = new ArrayList<>();
        final Description description = new Description();
        description.setTextDesc("Chocolate Cake");
        description.setTextLanguage(LANGUAGE);
        description.setTextDescType(ProductEnums.TextDescType.LONG);
        productDescriptions.add(description);
        price.setProductDescriptions(productDescriptions);
        final ProductGroups productGroups = new ProductGroups();
        productGroups.setOrder(ProductGroups.OrderType.NORMAL);
        productGroups.setHospOrderingGrpID("11223344");
        price.setGroups(productGroups);
        final StoreDisplaySales storeDisplaySales = new StoreDisplaySales();
        storeDisplaySales.setCouponAccepted(true);
        storeDisplaySales.setDisplayMethod(StoreDisplaySales.DisplayMethod.DISPLAY_PACK);
        storeDisplaySales.setServiceWarranty(false);
        storeDisplaySales.setHospStkMovementType(StoreDisplaySales.HospStkMoveType.AUTOMATIC);
        price.setStoreDisplaySales(storeDisplaySales);
        PriceEvent.Data data = new PriceEvent.Data();
        data.setPrice(price);
        priceEvent.setData(data);
        return priceEvent;
    }
}
