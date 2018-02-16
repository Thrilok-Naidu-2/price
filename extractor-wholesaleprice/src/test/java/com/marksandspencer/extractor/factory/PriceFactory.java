package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;

public class PriceFactory {

	private static final LocalDate VALID_FROM_DATE_DEFAULT = LocalDate.parse("2017-05-12");

	private static final String PRODUCT_ID_DEFAULT = "000000060121084006";

	private static final int SECONDS_IN_HOUR = 3600;

	private static final Instant CREATED_TIMESTAMP_DEFAULT = InstantUtils.fromIsoDateTime("2017-05-12T07:01:13Z");

	private static final Instant CREATED_TIMESTAMP_PAST = CREATED_TIMESTAMP_DEFAULT.minusSeconds(SECONDS_IN_HOUR);

	private static final String AMOUNT_13 = "13.00";

	private static final String AMOUNT_23 = "23.00";

	private static final String AMOUNT_30 = "30.00";


	private static final LocalDate VALID_FROM_DATE_1 = LocalDate.parse("2017-02-24");

	private static final LocalDate VALID_TO_DATE_1 = LocalDate.parse("2017-07-29");

	private static final LocalDate VALID_FROM_DATE_2 = LocalDate.parse("2017-07-30");

	private static final LocalDate VALID_TO_DATE_2 = LocalDate.parse("2017-08-29");

	private static final LocalDate VALID_FROM_DATE_3 = LocalDate.parse("2017-08-30");

	private static final String NODE_ID_Z541 = "41";

	private static final String NODE_ID_Z531 = "31";

	private static PriceInfo PRICE_INFO_FULL_PRICE = new PriceInfoBuilder().validFrom(VALID_FROM_DATE_DEFAULT).build();

	private static PriceInfo PRICE_INFO_FULL_PRICE_WITH_MULTIPLE_CURRENCIES = new PriceInfoBuilder().validFrom(VALID_FROM_DATE_DEFAULT).buildWithMultipleCurrencies();


	private static Price buildPrice(final PriceHierarchy... priceHierarchies) {
		final Price price = new Price();
		price.setCreatedTimeStamp(CREATED_TIMESTAMP_DEFAULT);
		price.setProductId(PRODUCT_ID_DEFAULT);
		price.setPriceHierarchies(Arrays.asList(priceHierarchies));

		return price;
	}

	private static Price buildPrice(final Instant createdTimestamp, final PriceHierarchy... priceHierarchies) {
		final Price price = buildPrice(priceHierarchies);
		price.setCreatedTimeStamp(createdTimestamp);

		return price;
	}

	public static Price getWholesalePriceWithMultipleHierarchies() {
		final PriceHierarchy priceHierarchy1 = PriceHierarchyFactory.buildPriceHierarchy(PRICE_INFO_FULL_PRICE);
		final PriceHierarchy priceHierarchy2 = PriceHierarchyFactory.buildPriceHierarchy(NODE_ID_Z541, PRICE_INFO_FULL_PRICE);

		return PriceFactory.buildPrice(priceHierarchy1, priceHierarchy2);
	}



	public static Price getExistingPrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(NODE_ID_Z531, PriceInfoFactory.buildPriceInfoValidRelativeToToday(-10, 20));
		return PriceFactory.buildPrice(priceHierarchy);
	}

	public static Price getWholesalePrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PRICE_INFO_FULL_PRICE);
		return buildPrice(priceHierarchy);
	}

	public static Price getWholesalePriceWithMultipleCurrencies() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PRICE_INFO_FULL_PRICE_WITH_MULTIPLE_CURRENCIES);
		return buildPrice(priceHierarchy);
	}

	public static Price getWholeSaePriceOutofSequenceWithDifferentHierarchy() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PRICE_INFO_FULL_PRICE);
		final PriceHierarchy dffPriceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(NODE_ID_Z541, PRICE_INFO_FULL_PRICE);

		return PriceFactory.buildPrice(CREATED_TIMESTAMP_PAST, priceHierarchy, dffPriceHierarchy);
	}

	public static Price getWholesalePriceWithPastCurrentAndFutureDatedRecords() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_DEFAULT)
						.validTo(VALID_FROM_DATE_DEFAULT.plusMonths(1))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_DEFAULT.plusMonths(1).plusDays(1))
						.amount(new BigDecimal(AMOUNT_13))
						.build()
		);

		return PriceFactory.buildPrice(InstantUtils.fromIsoDateTime("2017-07-03T07:46:57Z"), priceHierarchy);
	}

	public static Price getWholesalePriceWithCurrentAndFutureDates() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_DEFAULT)
						.amount(new BigDecimal(AMOUNT_30))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_1)
						.validTo(VALID_TO_DATE_1)
						.amount(new BigDecimal(AMOUNT_13))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_2)
						.validTo(VALID_TO_DATE_2)
						.amount(new BigDecimal(AMOUNT_23))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_3)
						.amount(new BigDecimal(AMOUNT_23))
						.build()
		);

		return PriceFactory.buildPrice(InstantUtils.fromIsoDateTime("2017-05-12T07:01:13"), priceHierarchy);
	}

	public static Price getWholesalePriceForDifferentDates() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_1)
						.validTo(VALID_TO_DATE_1)
						.amount(new BigDecimal(AMOUNT_13))
						.build(),
				new PriceInfoBuilder()
						.validFrom(VALID_FROM_DATE_2)
						.amount(new BigDecimal(AMOUNT_23))
						.build()
		);

		return PriceFactory.buildPrice(priceHierarchy);
	}
}
