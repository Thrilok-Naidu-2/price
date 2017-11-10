package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.time.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PriceFactory {

	private static final LocalDate VALID_FROM_DATE_DEFAULT = LocalDate.parse("2017-05-12");

	private static final LocalDate VALID_TO_DATE_DEFAULT = LocalDate.parse("9999-12-31");

	private static final String AMOUNT_DEFAULT = "30.00";

	private static final String AMOUNT_13 = "13.00";

	private static final String AMOUNT_23 = "23.00";

	private static final String CURRENCY_DEFAULT = "GBP";

	private static final LocalDate VALID_FROM_DATE_1 = LocalDate.parse("2017-02-24");

	private static final LocalDate VALID_TO_DATE_1 = LocalDate.parse("2017-07-29");

	private static final LocalDate VALID_FROM_DATE_2 = LocalDate.parse("2017-07-30");

	private static final LocalDate VALID_TO_DATE_2 = LocalDate.parse("2017-08-29");

	private static final LocalDate VALID_FROM_DATE_3 = LocalDate.parse("2017-08-30");

	private static final LocalDate VALID_TO_DATE_3 = LocalDate.parse("2017-09-29");

	private static final LocalDate VALID_FROM_DATE_4 = LocalDate.parse("2017-09-30");

	private static final String PRICE_TYPE_INDICATOR_RETAIL = "RETAIL";

	private static final String PRICE_TYPE_INDICATOR_PROMOTIONAL = "TPR";

	private static final Instant CREATED_TIMESTAMP_PAST = InstantUtils.fromIsoDateTime("2017-07-03T07:46:57Z");

	private static PriceInfo PRICE_INFO_FULL_PRICE = new PriceInfoBuilder().validFrom(VALID_FROM_DATE_DEFAULT).build();

	public static Price getPriceWithMainChainSite() {
		return new PriceBuilder()
				.withPriceHierarchy(new PriceHierarchyBuilder()
					.hierarchyType(Constant.MAINCHAIN)
					.withPriceInfo(PRICE_INFO_FULL_PRICE)
					.build()
				)
				.build();
	}

	public static Price getPriceWithMainChainSiteAndTpr() {
		return new PriceBuilder()
				.withPriceHierarchy(new PriceHierarchyBuilder()
					.hierarchyType(Constant.MAINCHAIN)
					.withPriceInfo(new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_1)
						.validTo(VALID_TO_DATE_1)
						.amount(new BigDecimal(AMOUNT_13))
						.priceTypeCondition(PRICE_TYPE_INDICATOR_PROMOTIONAL)
						.build()
					)
					.withPriceInfo(new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_2)
						.amount(new BigDecimal(AMOUNT_23))
						.build()
					)
					.build()
				)
				.build();
	}

	public static Price getPriceWithCurrentAndFutureDatedRecords() {
		return new PriceBuilder()
				.createdTimestamp(CREATED_TIMESTAMP_PAST)
				.withPriceHierarchy(new PriceHierarchyBuilder()
						.hierarchyType(Constant.MAINCHAIN)
						.withPriceInfo(new PriceInfoBuilder()
							.validFrom(VALID_FROM_DATE_DEFAULT)
							.validTo(VALID_FROM_DATE_DEFAULT.plusMonths(1))
							.build()
						)
						.withPriceInfo(new PriceInfoBuilder()
							.validFrom(VALID_FROM_DATE_DEFAULT.plusMonths(1).plusDays(1))
							.amount(new BigDecimal(AMOUNT_13))
							.build()
						)
						.build()
				).build();
	}

	public static Price getPriceWithMainChainAndOutletSite() {
		return new PriceBuilder()
				.withPriceHierarchy(new PriceHierarchyBuilder()
					.hierarchyType(Constant.MAINCHAIN)
					.withPriceInfo(PRICE_INFO_FULL_PRICE)
					.build()
				)
				.withPriceHierarchy(new PriceHierarchyBuilder()
					.hierarchyType(Constant.OUTLET)
					.withPriceInfo(PRICE_INFO_FULL_PRICE)
					.build()
				).build();
	}

	public static Price getPriceWithMainChainAndOutOfSequenceOutletSite() {
		final PriceInfo priceInfo = new PriceInfoBuilder()
				.validFrom(VALID_FROM_DATE_DEFAULT)
				.validTo(VALID_TO_DATE_DEFAULT)
				.build();

		return new PriceBuilder()
				.pastCreatedTimestamp()
				.withPriceHierarchy(new PriceHierarchyBuilder()
						.hierarchyType(Constant.MAINCHAIN)
						.withPriceInfo(priceInfo)
						.build()
				)
				.withPriceHierarchy(new PriceHierarchyBuilder()
						.hierarchyType(Constant.OUTLET)
						.withPriceInfo(priceInfo)
						.build()
				).build();
	}

	public static Price getExistingPrice() {
		return new PriceBuilder()
				.withPriceHierarchy(new PriceHierarchyBuilder()
						.hierarchyType(Constant.OUTLET)
						.withPriceInfo(new PriceInfoBuilder()
							.validFrom(LocalDate.now().minusDays(10))
							.validTo(LocalDate.now().plusDays(20))
							.build()
						)
						.build()
				).build();
	}

	public static Price getExistingPriceWithSameHierarchyType() {
		return new PriceBuilder()
				.withPriceHierarchy(new PriceHierarchyBuilder()
						.hierarchyType(Constant.MAINCHAIN)
						.withPriceInfo(new PriceInfoBuilder()
							.validFrom(LocalDate.now().minusDays(10))
							.validTo(LocalDate.now().plusDays(20))
							.build()
						)
						.build()
				).build();
	}

	//Factory to Test Date Split
	public static Price getPriceWithMainChainHierarchyTypeAndPastAndFutureDates() {
		return new PriceBuilder()
				.futureCreatedTimestamp()
				.withPriceHierarchy(new PriceHierarchyBuilder()
						.hierarchyType(Constant.MAINCHAIN)
						.withPriceInfo(new PriceInfoBuilder()
							.validFrom(VALID_FROM_DATE_1)
							.validTo(VALID_TO_DATE_1)
							.amount(new BigDecimal(AMOUNT_13))
							.build()
						)
						.withPriceInfo(new PriceInfoBuilder()
							.validFrom(VALID_FROM_DATE_2)
							.validTo(VALID_TO_DATE_2)
							.amount(new BigDecimal(AMOUNT_23))
							.build()
						)
						.withPriceInfo(new PriceInfoBuilder()
								.validFrom(VALID_FROM_DATE_3)
								.validTo(VALID_TO_DATE_3)
								.amount(new BigDecimal(AMOUNT_13))
								.build()
						)
						.withPriceInfo(new PriceInfoBuilder()
								.validFrom(VALID_FROM_DATE_4)
								.amount(new BigDecimal(AMOUNT_23))
								.build()
						)
						.build()
				).build();
	}

	public static List<Price> getPriceList(final Price newPrice) {
		final List<Price> newPriceList = new ArrayList<>();
		newPriceList.add(newPrice);
		return  newPriceList;
	}
}
