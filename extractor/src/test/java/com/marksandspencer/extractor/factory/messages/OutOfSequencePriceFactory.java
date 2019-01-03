package com.marksandspencer.extractor.factory.messages;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class OutOfSequencePriceFactory {
	private static final String PRODUCT_ID_DEFAULT = "000000060121084006";

	private static final Instant CREATED_TIMESTAMP_DEFAULT = InstantUtils.fromIsoDateTime("2018-02-22T07:01:13Z");

	private static final Instant CREATED_TIMESTAMP1 = InstantUtils.fromIsoDateTime("2018-03-05T07:01:13Z");

	private static final Instant CREATED_TIMESTAMP2 = CREATED_TIMESTAMP_DEFAULT.plus(2, ChronoUnit.DAYS);

	private static final Instant CREATED_TIMESTAMP3 = CREATED_TIMESTAMP_DEFAULT.minus(1, ChronoUnit.DAYS);

	private static final Instant CREATED_TIMESTAMP4 = CREATED_TIMESTAMP1.plus(1, ChronoUnit.DAYS);

	private static final Instant CREATED_TIMESTAMP6 = CREATED_TIMESTAMP2.plus(1, ChronoUnit.HOURS);

	private static final Instant CREATED_TIMESTAMP7 = CREATED_TIMESTAMP2.plus(2, ChronoUnit.HOURS);

	private static final Instant CREATED_TIMESTAMP8 = CREATED_TIMESTAMP1.minus(1, ChronoUnit.DAYS);


	private static final String AMOUNT_10 = "10.00";

	private static final String AMOUNT_25 = "25.00";

	private static final String AMOUNT_26 = "26.00";

	private static final String AMOUNT_27 = "27.00";

	private static final String AMOUNT_27_50 = "27.50";

	private static final String AMOUNT_28 = "28.00";

	private static final String AMOUNT_30 = "30.00";

	private static final String AMOUNT_31 = "31.00";

	private static final String AMOUNT_32 = "32.00";

	private static final String AMOUNT_33 = "33.00";

	private static final String AMOUNT_35 = "35.00";

	private static final String AMOUNT_38 = "38.00";

	private static final LocalDate VALID_FROM_DATE_FEB_22 = LocalDate.parse("2018-02-22");

	private static final LocalDate VALID_TO_DATE_FEB_23 = LocalDate.parse("2018-02-23");

	private static final LocalDate VALID_TO_DATE_FEB_24 = LocalDate.parse("2018-02-24");

	private static final LocalDate VALID_TO_DATE_FEB_25 = LocalDate.parse("2018-02-25");

	private static final LocalDate VALID_TO_DATE_FEB_26 = LocalDate.parse("2018-02-26");

	private static final LocalDate VALID_TO_DATE_FEB_27 = LocalDate.parse("2018-02-27");

	private static final LocalDate VALID_TO_DATE_FEB_28 = LocalDate.parse("2018-02-28");

	private static final LocalDate VALID_TO_DATE_MAR_05 = LocalDate.parse("2018-03-05");

	private static final LocalDate VALID_TO_DATE_MAR_06 = LocalDate.parse("2018-03-06");

	private static final LocalDate VALID_TO_DATE_DEFAULT = LocalDate.parse("9999-12-31");

	private static final LocalDate VALID_TO_DATE_MAR_02 = LocalDate.parse("2018-03-02");

	private static final LocalDate VALID_TO_DATE_MAR_01 = LocalDate.parse("2018-03-01");

	private static final LocalDate VALID_TO_DATE_MAR_07 = LocalDate.parse("2018-03-07");

	private static final LocalDate VALID_TO_DATE_MAR_08 = LocalDate.parse("2018-03-08");

	private static final LocalDate VALID_TO_DATE_MAR_09 = LocalDate.parse("2018-03-09");

	private static final LocalDate VALID_TO_DATE_MAR_10 = LocalDate.parse("2018-03-10");

	private static final LocalDate VALID_TO_DATE_MAR_11 = LocalDate.parse("2018-03-11");

	private static final LocalDate VALID_TO_DATE_MAR_12 = LocalDate.parse("2018-03-12");

	private static final LocalDate VALID_TO_DATE_MAR_13 = LocalDate.parse("2018-03-13");

	private static final LocalDate VALID_TO_DATE_MAR_15 = LocalDate.parse("2018-03-15");

	private static final LocalDate VALID_TO_DATE_MAR_16 = LocalDate.parse("2018-03-16");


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

		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);

	}

	public static Price buildVka0SlottedBetweenExistingPrice() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(new PriceInfoBuilder()
				.validFrom(VALID_TO_DATE_MAR_01)
				.validTo(VALID_TO_DATE_MAR_01)
				.isTpr()
				.lastUpdated(CREATED_TIMESTAMP3)
				.build());

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build());

		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP3)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build());


		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	public static Price buildSlottedPrices() {

		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_MAR_12)
						.lastUpdated(CREATED_TIMESTAMP3)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_13)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_35))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP4);

	}

	public static Price buildVka0SlottedPrices() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(new PriceInfoBuilder()
				.validFrom(VALID_TO_DATE_MAR_10)
				.validTo(VALID_TO_DATE_MAR_12)
				.isTpr()
				.lastUpdated(CREATED_TIMESTAMP3)
				.build());

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_13)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_35))
						.build());


		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_MAR_12)
						.lastUpdated(CREATED_TIMESTAMP3)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_13)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_35))
						.build());


		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP4, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		return buildPrice(CREATED_TIMESTAMP4, PRODUCT_ID_DEFAULT, priceHierarchy);


	}

	public static Price buildSlottedPricesForSingleDay() {

		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_MAR_10)
						.lastUpdated(CREATED_TIMESTAMP3)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_11)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_35))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP4);

	}


	public static Price buildVka0SlottedPricesForSingleDay() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(new PriceInfoBuilder()
				.validFrom(VALID_TO_DATE_MAR_10)
				.validTo(VALID_TO_DATE_MAR_10)
				.isTpr()
				.lastUpdated(CREATED_TIMESTAMP3)
				.build());

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_11)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_35))
						.build());


		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_MAR_10)
						.lastUpdated(CREATED_TIMESTAMP3)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_11)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_35))
						.build());


		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP4, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		return buildPrice(CREATED_TIMESTAMP4, PRODUCT_ID_DEFAULT, priceHierarchy);


	}

	public static Price buildPricesWithNonOverLappingPeriod() {

		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);

	}

	public static Price buildVka0PricesWithNonOverLappingPeriod() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP2)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_08)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP3)
						.build()
		);

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP2)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_08)
						.lastUpdated(CREATED_TIMESTAMP3)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_09)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);

	}

	public static Price getPriceListWithSameLastUpdatedDatesAsExistingPrice() {


		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_07)
						.validTo(VALID_TO_DATE_MAR_06)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);

	}

	public static Price getDircModiPrice() {

		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP6)
						.amount(new BigDecimal(AMOUNT_25))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};

		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);
	}

	public static Price getDircModiModiPrice() {

		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP8)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445930)
						.build(),

				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);
	}

	public static Price getDircModiDircPrice() {
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_10))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_30))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_32))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};

		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);
	}

	public static Price getModiPrice() {
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP6)
						.amount(new BigDecimal(AMOUNT_25))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);
	}

	public static Price getModiDircModiPrice() {
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP8)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445930)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);
	}

	private static Price buildPriceWithCombinedPriceInfos(final PriceInfo[] defaultPriceInfo, final PriceInfo[] priceInfos) {
		PriceInfo[] finalPriceInfo = Stream.of(defaultPriceInfo, priceInfos).flatMap(Stream::of).toArray(PriceInfo[]::new);
		PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1, finalPriceInfo);
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	private static Price buildPriceFromPriceInfos(final PriceInfo[] priceInfos, final Instant createdTimeStamp) {
		PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(createdTimeStamp, priceInfos);
		return buildPrice(createdTimeStamp, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	public static Price getOutofSequencePriceListPrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP2,
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_02)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_31))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_07)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_35))
						.build());
		return buildPrice(CREATED_TIMESTAMP2, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	public static Price getPriceListPriceForDifferentNode() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1,
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_27_50))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),

				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_13)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build());
		final PriceHierarchy priceHierarchy2 = PriceHierarchyFactory.buildOrganisationPriceHierarchy(CREATED_TIMESTAMP2,
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_35))
						.build());
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy2, priceHierarchy);
	}

	public static Price getPriceListForMultipleHierarchies() {
		final PriceHierarchy priceHierarchy1 = buildAllPriceListLayers();
		final PriceHierarchy priceHierarchy2 = PriceHierarchyFactory.buildOrganisationPriceHierarchy(CREATED_TIMESTAMP2,
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_35))
						.build());
		return buildPrice(CREATED_TIMESTAMP4, PRODUCT_ID_DEFAULT, priceHierarchy2, priceHierarchy1);
	}

	private static PriceHierarchy buildAllPriceListLayers() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP7)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP7)
						.build()
		);

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_13)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_35))
						.build()
		);

		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP7)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP7)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_13)
						.validTo(VALID_TO_DATE_MAR_15)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_16)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP4)
						.amount(new BigDecimal(AMOUNT_35))
						.build()
		);

		return PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP4, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
	}

	public static Price getPriceListPrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1,
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_27_50))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),

				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build());
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	public static Price getVKa0PriceListPrice() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(new PriceInfoBuilder()
				.validFrom(VALID_TO_DATE_FEB_26)
				.validTo(VALID_TO_DATE_FEB_27)
				.isTpr()
				.lastUpdated(CREATED_TIMESTAMP2)
				.build());

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP2)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);

	}

	public static Price getVKa0AndVkp0PriceListPrice() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP2)
						.build()
//				,
//				new PriceInfoBuilder()
//						.validFrom(VALID_TO_DATE_MAR_02)
//						.validTo(VALID_TO_DATE_MAR_05)
//						.isTpr()
//						.lastUpdated(CREATED_TIMESTAMP2)
//						.build()
		);

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);
		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.lastUpdated(CREATED_TIMESTAMP2)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);

	}

	public static Price getMultipleVKa0AndVkp0PriceListPrice() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP7)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP7)
						.isTpr()
						.build()
		);

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.lastUpdated(CREATED_TIMESTAMP7)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP7)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);

	}

	public static Price getOverlappingVKa0AndVkp0PriceListPrice() {

		final List<PriceInfo> vka0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_27)
						.validTo(VALID_TO_DATE_MAR_01)
						.isTpr()
						.lastUpdated(CREATED_TIMESTAMP2)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP2)
						.isTpr()
						.build()
		);

		final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_27)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_27))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		List<PriceInfo> mergedPriceInfoList = Arrays.asList(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_26)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_27)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP2)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_02)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP2)
						.isTpr()
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()
		);

		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);

	}


	public static PriceInfo buildVkp0PriceInfo(final LocalDate startDate, final LocalDate endDate, final BigDecimal amount) {
		return new PriceInfoBuilder()
				.validFrom(startDate)
				.validTo(endDate)
				.amount(amount)
				.build();
	}

	public static Price getDircPrice() {
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);
	}


	public static Price getModiDircPrice() {
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_10))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_30))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_07)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_32))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_08)
						.validTo(VALID_TO_DATE_MAR_09)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_10)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build()};
		return buildPriceFromPriceInfos(priceInfos, CREATED_TIMESTAMP1);
	}

	public static ReconciliationData buildReconciliationData() {
		ReconciliationData reconciliationData = new ReconciliationData();
		reconciliationData.setMessageId(PriceValues.MESSAGE_ID);
		reconciliationData.setIdocNumber(PriceValues.IDOC_NUMBER);
		reconciliationData.setLastUpdated(CREATED_TIMESTAMP1);
		return reconciliationData;
	}

}
