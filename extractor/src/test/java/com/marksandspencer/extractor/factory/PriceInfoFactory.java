package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class PriceInfoFactory {

	private static final LocalDate VALID_FROM_DATE_1 = LocalDate.parse("2017-05-12");

	private static final LocalDate VALID_TO_DATE_1 = LocalDate.parse("2017-07-29");

	private static final LocalDate VALID_FROM_DATE_2 = LocalDate.parse("2017-08-14");

	private static final LocalDate VALID_TO_DATE_2 = LocalDate.parse("2025-12-31");

	private static final PriceEnums.ConditionType TEMP_PRICE_REDUCTION = PriceEnums.ConditionType.TPR;

	private static final BigDecimal AMOUNT_13 = new BigDecimal("13.00");

	private static final BigDecimal AMOUNT_14 = new BigDecimal("2.10");

	private static final LocalDate VALID_FROM_DATE_3 = LocalDate.parse("2017-08-14");

	private static final Instant CREATED_TIMESTAMP_DEFAULT = InstantUtils.fromIsoDateTime("2017-05-12T07:01:13Z");

	private static final Instant LAST_UPDATED_TIMESTAMP = InstantUtils.fromIsoDateTime("2017-08-14T10:55:06");

	private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";

	private static final String STORE_PRICE_MESSAGE_ID = "a6627ad380d611e7a52700001a761956";

	public static PriceInfo buildPriceInfo() {
		return new PriceInfoBuilder()
				.validFrom(VALID_FROM_DATE_1)
				.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
				.messageId(MESSAGE_ID)
				.build();
	}

	public static PriceInfo buildUpdatedPriceInfo() {
		return new PriceInfoBuilder()
				.validFrom(LocalDate.now().plusDays(2))
				.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
				.messageId(MESSAGE_ID)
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
				.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
				.messageId(MESSAGE_ID)
				.build();
	}

	private static PriceInfo buildMergedPriceInfo2() {
		return new PriceInfoBuilder()
				.validFrom(LocalDate.now().plusDays(2))
				.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
				.messageId(MESSAGE_ID)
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

	public static PriceInfo buildStorePriceInfoList() {
		return new PriceInfoBuilder()
				.validFrom(VALID_FROM_DATE_3)
				.validTo(VALID_TO_DATE_2)
				.priceTypeCondition(TEMP_PRICE_REDUCTION)
				.conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
				.amount(AMOUNT_14)
				.lastUpdated(LAST_UPDATED_TIMESTAMP)
				.messageId(STORE_PRICE_MESSAGE_ID)
				//.currency("EUR")
				.currency("GBP")
				.build();
	}

	public static PriceInfo buildStorePriceInfoForMultipleCurrenciesList() {
		return new PriceInfoBuilder()
			            .validFrom(VALID_FROM_DATE_2)
				        .validTo(VALID_TO_DATE_2)
				     	.priceTypeCondition(TEMP_PRICE_REDUCTION)
						.conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
						.messageId(STORE_PRICE_MESSAGE_ID)
						.lastUpdated(LAST_UPDATED_TIMESTAMP)
						//	.amount(AMOUNT_14)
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
}
