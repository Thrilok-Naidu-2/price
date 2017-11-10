package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class PriceInfoFactory {

	private static final LocalDate VALID_FROM_DATE_1 = LocalDate.parse("2017-05-12");

	private static final LocalDate VALID_TO_DATE_1 = LocalDate.parse("2017-07-29");

	private static final String TEMP_PRICE_REDUCTION = "TPR";

	private static final BigDecimal AMOUNT_13 = new BigDecimal("13.00");

	public static List<PriceInfo> buildPriceInfoList() {
		final PriceInfo priceInfo = buildPriceInfo();
		return Arrays.asList(priceInfo);
	}

	public static PriceInfo buildPriceInfo() {
		return new PriceInfoBuilder()
				.validFrom(VALID_FROM_DATE_1)
				.build();
	}

	public static List<PriceInfo> buildUpdatedPriceInfoList() {
		final PriceInfo priceInfo = buildUpdatedPriceInfo();
		return Arrays.asList(priceInfo);
	}

	private static PriceInfo buildUpdatedPriceInfo() {
		return new PriceInfoBuilder()
				.validFrom(LocalDate.now().plusDays(2))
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
				.build();
	}

	private static PriceInfo buildMergedPriceInfo2() {
		return new PriceInfoBuilder()
				.validFrom(LocalDate.now().plusDays(2))
				.amount(AMOUNT_13)
				.build();
	}

	public static List<PriceInfo> buildNewPriceInfoList() {
		return Arrays.asList(
				new PriceInfoBuilder()
					.validFrom(getDateInDaysFromToday(-2))
					.validTo(getDateInDaysFromToday(10))
					.build(),
				new PriceInfoBuilder()
					.validFrom(getDateInDaysFromToday(11))
					.validTo(getDateInDaysFromToday(20))
					.priceTypeCondition(TEMP_PRICE_REDUCTION)
					.build(),
				new PriceInfoBuilder()
					.validFrom(getDateInDaysFromToday(11))
					.build()
		);
	}

	public static List<PriceInfo> buildExpectedArrangedPriceInfoList() {
		return Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(getDateInDaysFromToday(-2))
						.validTo(getDateInDaysFromToday(10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(getDateInDaysFromToday(11))
						.validTo(getDateInDaysFromToday(20))
						.priceTypeCondition(TEMP_PRICE_REDUCTION)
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
					.priceTypeCondition(TEMP_PRICE_REDUCTION)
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
						.priceTypeCondition(TEMP_PRICE_REDUCTION)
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
					.priceTypeCondition(TEMP_PRICE_REDUCTION)
					.build(),
				new PriceInfoBuilder()
					.validFrom(getDateInDaysFromToday(-11))
					.validTo(getDateInDaysFromToday(30))
					.build(),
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
						.priceTypeCondition(TEMP_PRICE_REDUCTION)
						.build(),
				new PriceInfoBuilder()
						.validFrom(getDateInDaysFromToday(21))
						.validTo(getDateInDaysFromToday(30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(getDateInDaysFromToday(31))
						.build()
		);
	}

	public static List<PriceInfo> buildExpectedPriceInfoWithValidFromDateSameAsNewPriceInfoList() {
		final PriceInfo priceInfo = buildExpectedPriceInfoWithValidFromDateSameAsNewPriceInfo();
		return Arrays.asList(priceInfo);
	}

	private static PriceInfo buildExpectedPriceInfoWithValidFromDateSameAsNewPriceInfo() {
		return new PriceInfoBuilder()
				.validFrom(VALID_FROM_DATE_1)
				.validTo(VALID_TO_DATE_1)
				.amount(AMOUNT_13)
				.build();
	}

	public static List<PriceInfo> buildActualPriceInfoWithValidFromDateSameAsNewPriceInfoList() {
		final PriceInfo priceInfo = buildActualPriceInfoWithValidFromDateSameAsNewPriceInfo();
		return Arrays.asList(priceInfo);
	}

	private static PriceInfo buildActualPriceInfoWithValidFromDateSameAsNewPriceInfo() {
		return new PriceInfoBuilder()
				.validFrom(VALID_FROM_DATE_1)
				.validTo(VALID_TO_DATE_1)
				.amount(AMOUNT_13)
				.build();
	}

	public static List<PriceInfo> buildExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmountList() {
		final PriceInfo priceInfo = buildExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount();
		return Arrays.asList(priceInfo);
	}

	private static PriceInfo buildExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount() {
		return new PriceInfoBuilder()
				.validFrom(VALID_FROM_DATE_1)
				.amount(AMOUNT_13)
				.build();
	}

	public static List<PriceInfo> buildNewPriceInfoProductsWithPastCurrentAndFutureRecordsList() {
		return Arrays.asList(
				new PriceInfoBuilder()
					.validFrom(getDateInDaysFromToday(-60))
					.validTo(getDateInDaysFromToday(-30))
					.build(),
				new PriceInfoBuilder()
					.validFrom(getDateInDaysFromToday(-29))
					.validTo(getDateInDaysFromToday(10))
					.build()
		);
	}

	public static List<PriceInfo> buildExpectedPriceInfoProductsWithPastCurrentAndFutureRecordsList() {
		return Arrays.asList(
				new PriceInfoBuilder()
					.validFrom(getDateInDaysFromToday(-29))
					.validTo(getDateInDaysFromToday(10))
					.build()
		);
	}

}
