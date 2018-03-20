package com.marksandspencer.processor.factory;

import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.domain.persistence.PriceEnums;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import com.marksandspencer.processor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;

public class PriceFactory {

	private static final LocalDate VALID_FROM_DATE_DEFAULT = LocalDate.parse("2017-05-12");

	private static final LocalDate VALID_TO_DATE_DEFAULT = LocalDate.parse("9999-12-31");

	private static final String PRODUCT_ID_DEFAULT = "000000060121084006";

	private static final String PRODUCT_ID_DIRC = "000000000022335090";

	private static final int SECONDS_IN_HOUR = 3600;




	private static final Instant CREATED_TIMESTAMP_DEFAULT = InstantUtils.fromIsoDateTime("2018-02-22T07:01:13Z");

    private static final Instant CREATED_TIMESTAMP1 = InstantUtils.fromIsoDateTime("2018-03-05T07:01:13Z");

    private static final Instant CREATED_TIMESTAMP2 = InstantUtils.fromIsoDateTime("2018-02-24T07:01:13Z");

    private static final String AMOUNT_10 = "10.00";

    private static final String AMOUNT_20 = "20.00";

    private static final String AMOUNT_25 = "25.00";

    private static final String AMOUNT_26 = "26.00";

    private static final String AMOUNT_27 = "27.00";

    private static final String AMOUNT_28 = "28.00";

    private static final String AMOUNT_30 = "30.00";

    private static final String AMOUNT_38 = "38.00";




    private static final String AMOUNT_13 = "13.00";

	private static final String AMOUNT_23 = "23.00";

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

	private static final LocalDate VALID_FROM_DATE_CREATED_TIMESTAMP = LocalDate.parse("2017-05-12");


	private static final PriceEnums.ConditionType PRICE_TYPE_INDICATOR_PROMOTIONAL = PriceEnums.ConditionType.TPR;

	private static final String NODE_ID_Z200 = "1000";

	private static final String NODE_ID_ORGANISATION = "1000";

	private static final String NODE_ID_Z205 = "05";

	private static final String STORE_ID = "2148";

	private static final String DIRC_AMOUNT = "1.00";

	private static final LocalDate VALID_TO_DATE_FROM_DIRC_1 = LocalDate.parse("2014-03-25");

	private static final LocalDate VALID_TO_DATE_TO_DIRC_1 = LocalDate.parse("2014-08-04");

	private static final LocalDate VALID_TO_DATE_FROM_DIRC_2 = LocalDate.parse("2014-08-05");

	private static final LocalDate VALID_TO_DATE_TO_DIRC_2 = LocalDate.parse("2017-06-12");

	private static final LocalDate VALID_TO_DATE_FROM_DIRC_3 = LocalDate.parse("2017-06-13");

	private static final LocalDate VALID_TO_DATE_TO_DIRC_3 = LocalDate.parse("9999-12-31");

	private static final PriceEnums.ConditionType RETAIL = PriceEnums.ConditionType.RETAIL;

	private static final String CURRENCY_GBP = "GBP";

	private static final String UNIT_OF_PRICE_EA = "EA";

	private static PriceInfo PRICE_INFO_FULL_PRICE = new PriceInfoBuilder().validFrom(VALID_FROM_DATE_DEFAULT).build();

	private static PriceInfo PRICE_INFO_FULL_PRICE_WITH_MULTIPLE_CURRENCIES = new PriceInfoBuilder().validFrom(VALID_FROM_DATE_DEFAULT).buildWithMultipleCurrencies();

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



	public static Price getPriceWithMainChainSite() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PRICE_INFO_FULL_PRICE);
		return buildPrice(CREATED_TIMESTAMP_DEFAULT, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	public static Price getPriceWithMainChainAndMultipleCurrencies() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PRICE_INFO_FULL_PRICE_WITH_MULTIPLE_CURRENCIES);
		return buildPrice(CREATED_TIMESTAMP_DEFAULT, PRODUCT_ID_DEFAULT, priceHierarchy);
	}




	public static Price getPriceListPriceWithCurrentAndFutureDatedRecords() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(
				new PriceInfoBuilder()
					.validFrom(VALID_FROM_DATE_DEFAULT)
					.validTo(VALID_FROM_DATE_DEFAULT.plusMonths(2))
					.build(),
				new PriceInfoBuilder()
					.validFrom(VALID_FROM_DATE_DEFAULT.plusMonths(2).plusDays(1))
					.amount(new BigDecimal(AMOUNT_13))
					.build()
		);

		return PriceFactory.buildPrice(InstantUtils.fromIsoDateTime("2017-07-13T07:46:57Z"), priceHierarchy);
	}

	public static Price getPriceListAndOrganisationPrice() {
		final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PRICE_INFO_FULL_PRICE);
		final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PRICE_INFO_FULL_PRICE);

		return PriceFactory.buildPrice(CREATED_TIMESTAMP_DEFAULT, priceListPriceHierarchy, organisationPriceHierarchy);
	}


	public static Price getExistingPrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(NODE_ID_Z205, PriceInfoFactory.buildPriceInfoValidRelativeToToday(-10, 20));
		return PriceFactory.buildPrice(CREATED_TIMESTAMP_DEFAULT, PRODUCT_ID_DEFAULT, priceHierarchy);
	}

	public static Price getExistingPriceWithSameHierarchyType() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceInfoFactory.buildPriceInfoValidRelativeToToday(-10, 20));
		return PriceFactory.buildPrice(CREATED_TIMESTAMP_DEFAULT, priceHierarchy);
	}



	public static Price getOrganisationPrice() {
		final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PRICE_INFO_FULL_PRICE);
		return PriceFactory.buildPrice(CREATED_TIMESTAMP_DEFAULT, organisationPriceHierarchy);
	}

	public static Price getStorePrice() {
		final PriceInfo priceInfo = PriceInfoFactory.buildStorePriceInfoList();
		final PriceHierarchy priceHierarchy =  PriceHierarchyFactory.buildStorePriceHierarchy(STORE_ID, priceInfo);
		return PriceFactory.buildPrice(InstantUtils.fromIsoDateTime("2017-08-14T10:55:06"), priceHierarchy);
	}

	public static Price getStorePriceWithMultipleCurrencies() {
		final PriceInfo priceInfo = PriceInfoFactory.buildStorePriceInfoForMultipleCurrenciesList();
		final PriceHierarchy priceHierarchy =  PriceHierarchyFactory.buildStorePriceHierarchy(STORE_ID, priceInfo);
		return PriceFactory.buildPrice(InstantUtils.fromIsoDateTime("2017-08-14T10:55:06"), priceHierarchy);
	}


	public static Price getStorePriceAndPriceList() {
		final PriceInfo priceInfo = PriceInfoFactory.buildStorePriceInfoList();
		final PriceHierarchy storePriceHierarchy =  PriceHierarchyFactory.buildStorePriceHierarchy(STORE_ID, priceInfo);
		final PriceHierarchy mainchainPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PRICE_INFO_FULL_PRICE);

		return PriceFactory.buildPrice(InstantUtils.fromIsoDateTime("2017-08-14T10:55:06"), mainchainPriceHierarchy, storePriceHierarchy);
	}






}