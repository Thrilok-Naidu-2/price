package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class PriceInfoFactoryBuilder {

    private static final LocalDate VALID_FROM_DATE_1 = LocalDate.parse("2017-05-12");

    private static final LocalDate VALID_TO_DATE_1 = LocalDate.parse("2017-07-29");

    private static final LocalDate VALID_FROM_DATE_2 = LocalDate.parse("2017-08-10");

    private static final LocalDate VALID_TO_DATE_2 = LocalDate.parse("2025-12-31");

    private static final PriceEnums.ConditionType TEMP_PRICE_REDUCTION = PriceEnums.ConditionType.TPR;

    private static final BigDecimal AMOUNT_13 = new BigDecimal("13.00");

    private static final BigDecimal AMOUNT_14 = new BigDecimal("2.10");

    private static final LocalDate VALID_FROM_DATE_3 = LocalDate.parse("2017-08-14");

    private static final Instant LAST_UPDATED_TIMESTAMP = PriceValues.CREATED_TIMESTAMP;

    private static final String STORE_PRICE_MESSAGE_ID = PriceValues.MESSAGE_ID_STORE;

    public static PriceInfo buildPriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .build();
    }

    public static PriceInfo buildPriceInfoValidToEndOfTime() {
        return new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validToEndOfTime()
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .build();
    }

    public static PriceInfo buildVkp0PriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2020)
                .build();
    }

    public static PriceInfo buildVka0PriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .isTpr()
                .build();
    }

    public static PriceInfo buildMergedLayerPriceInfo1() {
        return new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .build();
    }

    public static PriceInfo buildMergedLayerPriceInfo2() {
        return new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2020)
                .build();
    }

    public static List<PriceInfo> buildMergedLayersPriceInfoList() {
        final PriceInfo priceInfo1 = buildMergedLayerPriceInfo1();
        final PriceInfo priceInfo2 = buildMergedLayerPriceInfo2();

        return Arrays.asList(priceInfo1, buildVka0PriceInfo(), priceInfo2);
    }

    public static PriceInfo buildUpdatedPriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(LocalDate.now().plusDays(2))
                .validToEndOfTime()
                .amount(AMOUNT_13)
                .build();
    }

    public static List<PriceInfo> buildMergedPriceInfoList() {
        final PriceInfo priceInfo1 = buildMergedPriceInfo1();
        final PriceInfo priceInfo2 = buildMergedPriceInfo2();

        return Arrays.asList(priceInfo1, priceInfo2);
    }

    private static PriceInfo buildMergedPriceInfo1() {
        return new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(LocalDate.now().plusDays(1))
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .build();
    }

    private static PriceInfo buildMergedPriceInfo2() {
        return new PriceInfoBuilder()
                .validFrom(LocalDate.now().plusDays(2))
                .validToEndOfTime()
                .amount(AMOUNT_13)
                .build();
    }

    public static List<PriceInfo> buildNewPriceInfoList() {
        return Arrays.asList(
                buildPriceInfoValidRelativeToToday(-2, 10),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(11))
                        .validTo(getDateInDaysFromToday(20))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(11))
                        .build()
        );
    }

    public static List<PriceInfo> buildExpectedArrangedPriceInfoList() {
        return Arrays.asList(
                buildPriceInfoValidRelativeToToday(-2, 10),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(11))
                        .validTo(getDateInDaysFromToday(20))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(21))
                        .build()
        );
    }

    private static LocalDate getDateInDaysFromToday(final int days) {
        return LocalDate.now().plusDays(days);
    }

    public static List<PriceInfo> buildNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPriceList() {
        return Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(-11))
                        .validTo(getDateInDaysFromToday(20))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(11))
                        .build()
        );
    }

    public static List<PriceInfo> buildExpectedNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPriceList() {
        return Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(-11))
                        .validTo(getDateInDaysFromToday(20))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(21))
                        .build()
        );
    }

    public static List<PriceInfo> buildNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPriceList() {
        return Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(-11))
                        .validTo(getDateInDaysFromToday(20))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .build(),
                buildPriceInfoValidRelativeToToday(-11, 30),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(31))
                        .build()
        );
    }

    public static List<PriceInfo> buildExpectedNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPriceList() {
        return Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(-11))
                        .validTo(getDateInDaysFromToday(20))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .build(),
                buildPriceInfoValidRelativeToToday(21, 30),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(31))
                        .build()
        );
    }

    public static PriceInfo buildExpectedPriceInfoWithValidFromDateSameAsNewPriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(VALID_TO_DATE_1)
                .amount(AMOUNT_13)
                .build();
    }

    public static PriceInfo buildActualPriceInfoWithValidFromDateSameAsNewPriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .validTo(VALID_TO_DATE_1)
                .amount(AMOUNT_13)
                .build();
    }

    public static PriceInfo buildExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount() {
        return new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_1)
                .amount(AMOUNT_13)
                .build();
    }

    public static PriceInfo buildAlternativePriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_2)
                .validTo(PriceValues.VALID_TO_2)
                .amount(AMOUNT_13)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_FUTURE)
                .build();
    }

    public static PriceInfo buildStorePriceInfoList(final String amount) {
        return new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_STORE)
                .validTo(PriceValues.VALID_TO_STORE)
                .priceTypeCondition(TEMP_PRICE_REDUCTION)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .amount(new BigDecimal(amount))
                .lastUpdated(LAST_UPDATED_TIMESTAMP)
                .messageId(STORE_PRICE_MESSAGE_ID)
                .build();
    }

    public static PriceInfo buildStorePriceInfoList() {
        return buildStorePriceInfoList(PriceValues.AMOUNT_TPR);
    }

    public static PriceInfo buildStorePriceInfoForMultipleCurrenciesList() {
        return new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_2)
                        .validTo(VALID_TO_DATE_2)
                         .priceTypeCondition(TEMP_PRICE_REDUCTION)
                        .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                        .messageId(STORE_PRICE_MESSAGE_ID)
                        .lastUpdated(LAST_UPDATED_TIMESTAMP)
                        //    .amount(AMOUNT_14)
                        //.currency("EUR")
                        .buildStorePriceWithMultipleCurrencies();
    }

    public static List<PriceInfo> buildNewPriceInfoProductsWithPastCurrentAndFutureRecordsList() {
        return Arrays.asList(buildPriceInfoValidRelativeToToday(-60, -30), buildPriceInfoValidRelativeToToday(-29, 10));
    }

    public static List<PriceInfo> buildExpectedPriceInfoProductsWithPastCurrentAndFutureRecordsList() {
        return Arrays.asList(buildPriceInfoValidRelativeToToday(-29, 10));
    }

    public static PriceInfo buildPriceInfoValidRelativeToToday(final int validFromDay, final int validToDay) {
        return new PriceInfoBuilder()
                .validFrom(getDateInDaysFromToday(validFromDay))
                .validTo(getDateInDaysFromToday(validToDay))
                .build();
    }

    public static List<PriceInfo> buildMergedLayersPriceList() {
        return Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(-11))
                        .validTo(getDateInDaysFromToday(20))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .build(),
                buildPriceInfoValidRelativeToToday(21, 30),
                new PriceInfoBuilder()
                        .validFrom(getDateInDaysFromToday(31))
                        .build()
        );
    }
}
