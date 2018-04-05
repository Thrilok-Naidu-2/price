package com.marksandspencer.processor.factory;

import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;

public class PriceFactory {

    private static final String PRODUCT_ID_DEFAULT = "000000060121084006";

    private static final Instant CREATED_TIMESTAMP_DEFAULT = InstantUtils.fromIsoDateTime("2018-02-22T07:01:13Z");

    private static final Instant CREATED_TIMESTAMP1 = InstantUtils.fromIsoDateTime("2018-03-05T07:01:13Z");

    private static final Instant CREATED_TIMESTAMP2 = InstantUtils.fromIsoDateTime("2018-02-24T07:01:13Z");

    private static final Instant CREATED_TIMESTAMP3 = InstantUtils.fromIsoDateTime("2018-02-21T07:01:13Z");

    private static final Instant CREATED_TIMESTAMP4 = InstantUtils.fromIsoDateTime("2018-02-22T10:44:40Z");

    private static final Instant CREATED_TIMESTAMP5 = InstantUtils.fromIsoDateTime("2018-02-26T07:05:13Z");


    private static final String AMOUNT_10 = "10.00";

    private static final String AMOUNT_20 = "20.00";

    private static final String AMOUNT_25 = "25.00";

    private static final String AMOUNT_26 = "26.00";

    private static final String AMOUNT_27 = "27.00";

    private static final String AMOUNT_28 = "28.00";

    private static final String AMOUNT_30 = "30.00";

    private static final String AMOUNT_31 = "31.00";

    private static final String AMOUNT_32 = "32.00";

    private static final String AMOUNT_33 = "33.00";

    private static final String AMOUNT_35 = "35.00";

    private static final String AMOUNT_38 = "38.00";

    private static final LocalDate VALID_FROM_DATE_0 = LocalDate.parse("2018-02-21");

    private static final LocalDate VALID_FROM_DATE_1 = LocalDate.parse("2018-02-22");

    private static final LocalDate VALID_TO_DATE_1 = LocalDate.parse("2018-02-23");

    private static final LocalDate VALID_TO_DATE_2 = LocalDate.parse("2018-02-24");

    private static final LocalDate VALID_TO_DATE_3 = LocalDate.parse("2018-02-25");

    private static final LocalDate VALID_TO_DATE_4 = LocalDate.parse("2018-02-26");

    private static final LocalDate VALID_TO_DATE_5 = LocalDate.parse("2018-02-28");

    private static final LocalDate VALID_TO_DATE_6 = LocalDate.parse("2018-03-02");

    private static final LocalDate VALID_TO_DATE_7 = LocalDate.parse("2018-03-05");

    private static final LocalDate VALID_TO_DATE_8 = LocalDate.parse("2018-03-06");

    private static final LocalDate VALID_TO_DATE_9 = LocalDate.parse("9999-12-31");

    private static final LocalDate VALID_TO_DATE_10 = LocalDate.parse("2018-03-02");

    private static final LocalDate VALID_TO_DATE_11 = LocalDate.parse("2018-03-01");

    private static final LocalDate VALID_TO_DATE_12 = LocalDate.parse("2018-03-07");

    private static Price buildPrice(final Instant createdTimestamp, final String productId, final PriceHierarchy... priceHierarchies) {
        final Price price = new Price();
        price.setCreatedTimeStamp(createdTimestamp);
        price.setProductId(productId);
        price.setPriceHierarchies(Arrays.asList(priceHierarchies));

        return price;
    }

    private static Price buildPrice(final Instant createdTimestamp, final PriceHierarchy... priceHierarchies) {
        final Price price = buildPrice(createdTimestamp, PRODUCT_ID_DEFAULT, priceHierarchies);

        return price;
    }

    public static Price buildExistingPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(
                 new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(VALID_TO_DATE_1)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_10))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_1)
                .validTo(VALID_TO_DATE_2)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_20))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_2)
                .validTo(VALID_TO_DATE_5)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_30))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_5)
                .validTo(VALID_TO_DATE_11)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_32))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_11)
                .validTo(VALID_TO_DATE_7)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_33))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_7)
                .validTo(VALID_TO_DATE_8)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_28))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_8)
                .validTo(VALID_TO_DATE_9)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_38))
                .build());
        return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);

    }

    public static Price getPriceListPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(
                new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(VALID_TO_DATE_1)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_10))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_1)
                .validTo(VALID_TO_DATE_2)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_20))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_2)
                .validTo(VALID_TO_DATE_3)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_25))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_3)
                .validTo(VALID_TO_DATE_4)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_26))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_4)
                .validTo(VALID_TO_DATE_5)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_27))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_5)
                .validTo(VALID_TO_DATE_6)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_28))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_6)
                .validTo(VALID_TO_DATE_7)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_30))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_7)
                .validTo(VALID_TO_DATE_8)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_28))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_8)
                .validTo(VALID_TO_DATE_9)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_38))
                .build());
        return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
    }

    public static Price getOutofSequencePriceListPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_2)
                .validTo(VALID_TO_DATE_3)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_25))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_3)
                .validTo(VALID_TO_DATE_4)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_26))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_4)
                .validTo(VALID_TO_DATE_5)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_27))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_5)
                .validTo(VALID_TO_DATE_6)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_28))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_6)
                .validTo(VALID_TO_DATE_7)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_30))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_7)
                .validTo(VALID_TO_DATE_6)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_31))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_6)
                .validTo(VALID_TO_DATE_7)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_30))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_7)
                .validTo(VALID_TO_DATE_12)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_31))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_12)
                .validTo(VALID_TO_DATE_9)
                .creationDate(CREATED_TIMESTAMP2)
                .amount(new BigDecimal(AMOUNT_35))
                .build());
        return buildPrice(CREATED_TIMESTAMP2, PRODUCT_ID_DEFAULT, priceHierarchy);
    }


    public static Price getPriceListWithDifferentDateRangeAsExistingPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(
                new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(VALID_TO_DATE_1)
                .creationDate(CREATED_TIMESTAMP4)
                .amount(new BigDecimal(AMOUNT_25))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_1)
                .validTo(VALID_TO_DATE_2)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_20))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_2)
                .validTo(VALID_TO_DATE_5)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_30))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_5)
                .validTo(VALID_TO_DATE_11)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_32))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_11)
                .validTo(VALID_TO_DATE_7)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_33))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_7)
                .validTo(VALID_TO_DATE_8)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_28))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_8)
                .validTo(VALID_TO_DATE_9)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_38))
                .build());
        return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
    }

    public static Price getPriceListWithSameLastUpdatedDatesAsExistingPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(
                new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(VALID_TO_DATE_1)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_10))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_1)
                .validTo(VALID_TO_DATE_2)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_20))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_2)
                .validTo(VALID_TO_DATE_5)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_30))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_5)
                .validTo(VALID_TO_DATE_11)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_32))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_11)
                .validTo(VALID_TO_DATE_7)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_33))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_7)
                .validTo(VALID_TO_DATE_8)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_28))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_8)
                .validTo(VALID_TO_DATE_9)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_38))
                .build());
        return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
    }

    public static Price getPriceListWithFromDateEarlierThanExistingPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(
                new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_0)
                .validTo(VALID_FROM_DATE_0)
                .creationDate(CREATED_TIMESTAMP3)
                .amount(new BigDecimal(AMOUNT_25))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(VALID_TO_DATE_1)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_10))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_1)
                .validTo(VALID_TO_DATE_2)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_20))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_2)
                .validTo(VALID_TO_DATE_5)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_30))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_5)
                .validTo(VALID_TO_DATE_10)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_32))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_10)
                .validTo(VALID_TO_DATE_7)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_33))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_7)
                .validTo(VALID_TO_DATE_8)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_28))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_8)
                .validTo(VALID_TO_DATE_9)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_38))
                .build());
        return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
    }


    public static Price getPriceListWithDifferentLastUpdatedDatesAsExistingPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(
                new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(VALID_TO_DATE_1)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_10))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_1)
                .validTo(VALID_TO_DATE_2)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_20))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_2)
                .validTo(VALID_TO_DATE_5)
                .creationDate(CREATED_TIMESTAMP5)
                .amount(new BigDecimal(AMOUNT_25))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_5)
                .validTo(VALID_TO_DATE_11)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_32))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_11)
                .validTo(VALID_TO_DATE_7)
                .creationDate(CREATED_TIMESTAMP_DEFAULT)
                .amount(new BigDecimal(AMOUNT_33))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_7)
                .validTo(VALID_TO_DATE_8)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_28))
                .build(),
                new PriceInfoBuilder()
                .validFrom(VALID_TO_DATE_8)
                .validTo(VALID_TO_DATE_9)
                .creationDate(CREATED_TIMESTAMP1)
                .amount(new BigDecimal(AMOUNT_38))
                .build());
        return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
    }

}