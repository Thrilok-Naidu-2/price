package com.marksandspencer.extractor.factory.messages;

import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class OutOfSequencePriceFactory {
	private static final String PRODUCT_ID_DEFAULT = "000000060121084006";

	private static final Instant CREATED_TIMESTAMP_DEFAULT = InstantUtils.fromIsoDateTime("2018-02-22T07:01:13Z");

	private static final Instant CREATED_TIMESTAMP1 = InstantUtils.fromIsoDateTime("2018-03-05T07:01:13Z");

	private static final Instant CREATED_TIMESTAMP2 = CREATED_TIMESTAMP_DEFAULT.plus(2, ChronoUnit.DAYS);

	private static final Instant CREATED_TIMESTAMP3 = InstantUtils.fromIsoDateTime("2018-02-21T07:01:13Z");

	private static final Instant CREATED_TIMESTAMP4 = InstantUtils.fromIsoDateTime("2018-02-22T10:44:40Z");

	private static final Instant CREATED_TIMESTAMP5 = InstantUtils.fromIsoDateTime("2018-02-26T07:05:13Z");

	private static final Instant CREATED_TIMESTAMP6 = CREATED_TIMESTAMP2.plus(1, ChronoUnit.HOURS);

	private static final Instant CREATED_TIMESTAMP7 = CREATED_TIMESTAMP2.plus(2, ChronoUnit.HOURS);

	private static final Instant CREATED_TIMESTAMP8 = CREATED_TIMESTAMP1.minus(1, ChronoUnit.DAYS);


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

	private static final LocalDate VALID_FROM_DATE_FEB_21 = LocalDate.parse("2018-02-21");

	private static final LocalDate VALID_FROM_DATE_FEB_22 = LocalDate.parse("2018-02-22");

	private static final LocalDate VALID_TO_DATE_FEB_23 = LocalDate.parse("2018-02-23");

	private static final LocalDate VALID_TO_DATE_FEB_24 = LocalDate.parse("2018-02-24");

	private static final LocalDate VALID_TO_DATE_FEB_25 = LocalDate.parse("2018-02-25");

	private static final LocalDate VALID_TO_DATE_FEB_26 = LocalDate.parse("2018-02-26");

	private static final LocalDate VALID_TO_DATE_FEB_28 = LocalDate.parse("2018-02-28");

	private static final LocalDate VALID_TO_DATE_MAR_05 = LocalDate.parse("2018-03-05");

	private static final LocalDate VALID_TO_DATE_MAR_06 = LocalDate.parse("2018-03-06");

	private static final LocalDate VALID_TO_DATE_DEFAULT = LocalDate.parse("9999-12-31");

	private static final LocalDate VALID_TO_DATE_MAR_02 = LocalDate.parse("2018-03-02");

	private static final LocalDate VALID_TO_DATE_MAR_01 = LocalDate.parse("2018-03-01");

	private static final LocalDate VALID_TO_DATE_MAR_03 = LocalDate.parse("2018-03-03");

	private static final LocalDate VALID_TO_DATE_MAR_04 = LocalDate.parse("2018-03-04");

	private static final LocalDate VALID_TO_DATE_MAR_07 = LocalDate.parse("2018-03-07");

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
		PriceInfo[] defaultPriceInfo = getDefaultPriceInfos();
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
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
		return buildPriceWithCombinedPriceInfos(defaultPriceInfo, priceInfos);


	}

	public static Price getPriceListWithSameLastUpdatedDatesAsExistingPrice() {

		PriceInfo[] defaultPriceInfo = getDefaultPriceInfos();
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
				.validFrom(VALID_TO_DATE_FEB_28)
				.validTo(VALID_TO_DATE_MAR_01)
				.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
				.amount(new BigDecimal(AMOUNT_32))
				.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_05)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_33))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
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
		return buildPriceWithCombinedPriceInfos(defaultPriceInfo, priceInfos);

	}

	public static Price getDircModiPrice() {
		PriceInfo[] defaultPriceInfo = getDefaultPriceInfos();
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445930)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_03)
						.lastUpdated(CREATED_TIMESTAMP6)
						.amount(new BigDecimal(AMOUNT_25))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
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

		return buildPriceWithCombinedPriceInfos(defaultPriceInfo, priceInfos);
	}

	public static Price getDircModiModiPrice() {
		PriceInfo[] defaultPriceInfo = getDefaultPriceInfos();
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445930)
						.build(),

				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_03)
						.lastUpdated(CREATED_TIMESTAMP6)
						.amount(new BigDecimal(AMOUNT_25))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_04)
						.validTo(VALID_TO_DATE_MAR_04)
						.lastUpdated(CREATED_TIMESTAMP8)
						.amount(new BigDecimal(AMOUNT_26))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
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
		return buildPriceWithCombinedPriceInfos(defaultPriceInfo, priceInfos);
	}

	public static Price getDircModiDircPrice() {
		PriceInfo[] defaultPriceInfo = getDefaultPriceInfos();
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445930)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_03)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_25))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_04)
						.validTo(VALID_TO_DATE_MAR_04)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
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
		return buildPriceWithCombinedPriceInfos(defaultPriceInfo, priceInfos);
	}

	public static Price getModiPrice() {
		PriceInfo[] defaultPriceInfo = getDefaultPriceInfos();
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_03)
						.lastUpdated(CREATED_TIMESTAMP6)
						.amount(new BigDecimal(AMOUNT_25))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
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
		return buildPriceWithCombinedPriceInfos(defaultPriceInfo, priceInfos);
	}

	public static Price getModiDircModiPrice() {
		PriceInfo[] defaultPriceInfo = getDefaultPriceInfos();
		PriceInfo[] priceInfos = new PriceInfo[] {
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445930)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_03)
						.lastUpdated(CREATED_TIMESTAMP6)
						.amount(new BigDecimal(AMOUNT_25))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_04)
						.validTo(VALID_TO_DATE_MAR_04)
						.lastUpdated(CREATED_TIMESTAMP8)
						.amount(new BigDecimal(AMOUNT_26))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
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
		return buildPriceWithCombinedPriceInfos(defaultPriceInfo, priceInfos);
	}

	private static Price buildPriceWithCombinedPriceInfos(final PriceInfo[] defaultPriceInfo, final PriceInfo[] priceInfos) {
		PriceInfo[] finalPriceInfo = Stream.of(defaultPriceInfo, priceInfos).flatMap(Stream::of).toArray(PriceInfo[]::new);
		PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1, finalPriceInfo);
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	private static PriceInfo[] getDefaultPriceInfos() {
		return new PriceInfo[] {new PriceInfoBuilder()
				.validFrom(VALID_FROM_DATE_FEB_22)
				.validTo(VALID_TO_DATE_FEB_23)
				.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
				.amount(new BigDecimal(AMOUNT_10))
				.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_23)
						.validTo(VALID_TO_DATE_FEB_24)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_20))
						.build()};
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
						.validFrom(VALID_TO_DATE_FEB_25)
						.validTo(VALID_TO_DATE_FEB_26)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_28)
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

	public static Price getPriceListPrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1,
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_23)
						.validTo(VALID_TO_DATE_FEB_24)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_20))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_25)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_25))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_25)
						.validTo(VALID_TO_DATE_FEB_26)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_26)
						.validTo(VALID_TO_DATE_FEB_28)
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
						.validTo(VALID_TO_DATE_MAR_06)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build());
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	public static Price getDircPrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1,
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_23)
						.validTo(VALID_TO_DATE_FEB_24)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_20))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_MAR_04)
						.lastUpdated(CREATED_TIMESTAMP2)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445930)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
						.validTo(VALID_TO_DATE_MAR_06)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build());
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
	}


	public static Price getModiDircPrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(CREATED_TIMESTAMP1,
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_FEB_22)
						.validTo(VALID_TO_DATE_FEB_23)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_10))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_23)
						.validTo(VALID_TO_DATE_FEB_24)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_20))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_24)
						.validTo(VALID_TO_DATE_FEB_28)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_FEB_28)
						.validTo(VALID_TO_DATE_MAR_01)
						.lastUpdated(CREATED_TIMESTAMP_DEFAULT)
						.amount(new BigDecimal(AMOUNT_32))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_01)
						.validTo(VALID_TO_DATE_MAR_03)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_25))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_04)
						.validTo(VALID_TO_DATE_MAR_04)
						.lastUpdated(CREATED_TIMESTAMP7)
						.amount(new BigDecimal(AMOUNT_26))
						.idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_05)
						.validTo(VALID_TO_DATE_MAR_06)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_28))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_TO_DATE_MAR_06)
						.validTo(VALID_TO_DATE_DEFAULT)
						.lastUpdated(CREATED_TIMESTAMP1)
						.amount(new BigDecimal(AMOUNT_38))
						.build());
		return buildPrice(CREATED_TIMESTAMP1, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	public static OutOfSequenceOffset buildOutOfSequenceOffset() {

		OutOfSequenceOffset outOfSequenceOffset =  new OutOfSequenceOffset();
		List<String> offsets = new ArrayList<>();
		offsets.add("1");
		offsets.add("2");
		offsets.add("3");
		outOfSequenceOffset.setOffset(offsets);

		return  outOfSequenceOffset;
	}

}
