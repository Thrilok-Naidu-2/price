package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.datetime.InstantUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

public final class PriceValues {

    private static final int SECONDS_IN_HOUR = 3600;

    public static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";

    public static final String MESSAGE_ID_2019 = "590DB8B204D00970E10080000A9044F0";

    public static final  String IDOC_NUMBER = "0000001688445950";

    public static final  String I0020_TOPIC = "I0020";

    public static final  String IDOC_NUMBER_0000001688445940 = "0000001688445940";

    public static final  String IDOC_NUMBER_0000001688445930 = "0000001688445930";

    public static final String MESSAGE_ID_STORE = "a6627ad380d611e7a52700001a761956";

    public static final String ARTICLE_NUMBER = "000000060121084006";

    public static final String ARTICLE_NUMBER1 = "000000060121084007";

    public static final String ARTICLE_NUMBER_CATCHWEIGHT = "000000060121084008";

    public static final String ARTICLE_NUMBER_WHOLESALE = "000000000021107179";

    private static final String CREATED_TIMESTAMP_STRING = "2017-05-12T07:01:13Z";

    public static final Instant CREATED_TIMESTAMP = InstantUtils.fromIsoDateTime(CREATED_TIMESTAMP_STRING);

    public static final Instant CREATED_TIMESTAMP_START_OF_2016 = InstantUtils.fromIsoDateTime("2016-01-01T00:00:00Z");

    public static final Instant CREATED_TIMESTAMP_START_OF_2017 = InstantUtils.fromIsoDateTime("2017-01-01T00:00:00Z");

    public static final Instant CREATED_TIMESTAMP_START_OF_2018 = InstantUtils.fromIsoDateTime("2018-01-01T00:00:00Z");

    public static final Instant LAST_UPDATED_TIMESTAMP_START_OF_2018 = InstantUtils.fromIsoDateTime("2018-02-01T00:00:00Z");

    public static final Instant CREATED_TIMESTAMP_START_OF_2019 = InstantUtils.fromIsoDateTime("2019-01-01T00:00:00Z");

    public static final Instant CREATED_TIMESTAMP_START_OF_2020 = InstantUtils.fromIsoDateTime("2020-01-01T00:00:00Z");

    public static final Instant CREATED_TIMESTAMP_START_OF_2021 = InstantUtils.fromIsoDateTime("2021-01-01T00:00:00Z");

    public static final Instant CREATED_TIMESTAMP_PAST = PriceValues.CREATED_TIMESTAMP.minusSeconds(SECONDS_IN_HOUR);

    public static final Instant CREATED_TIMESTAMP_FUTURE = PriceValues.CREATED_TIMESTAMP.plusSeconds(SECONDS_IN_HOUR);

    public static final Instant CREATED_TIMESTAMP_FUTURE_DAY = CREATED_TIMESTAMP.plus(Duration.ofDays(1));

    public static final Instant CREATED_TIMESTAMP_FAR_FUTURE = InstantUtils.fromIsoDateTime("2017-07-13T07:46:57");

    public static final Instant CREATED_TIMESTAMP_DIRC = InstantUtils.fromIsoDateTime("2017-06-20T08:26:11Z");

    public static final Instant CREATED_TIMESTAMP_DIRC_FUTURE_DAY = InstantUtils.fromIsoDateTime("2017-06-21T08:26:11Z");

    public static final Instant CREATED_TIMESTAMP_MULTIPLE_CURRENCIES = InstantUtils.fromIsoDateTime("2017-05-15T07:01:13Z");

    public static final Instant CREATED_TIMESTAMP_DEACTIVATED_TPR_1 = InstantUtils.fromIsoDateTime("2019-04-24T13:59:34Z");

    public static final Instant CREATED_TIMESTAMP_DEACTIVATED_TPR_2 = InstantUtils.fromIsoDateTime("2019-05-07T13:51:14Z");

    public static final Instant CREATED_TIMESTAMP_DEACTIVATED_TPR_3 = InstantUtils.fromIsoDateTime("2019-06-19T10:43:08Z");


    public static final Instant CREATED_TIMESTAMP_DEACTIVATED_TPR_SC2_1 = InstantUtils.fromIsoDateTime("2019-03-27T13:59:55Z");

    public static final Instant CREATED_TIMESTAMP_DEACTIVATED_TPR_SC2_2 = InstantUtils.fromIsoDateTime("2019-06-18T11:07:56Z");

    public static final Instant CREATED_TIMESTAMP_DEACTIVATED_TPR_SC2_3 = InstantUtils.fromIsoDateTime("2019-03-28T16:06:14Z");

    public static final Instant CREATED_TIMESTAMP_DEACTIVATED_TPR_SC2_4 = InstantUtils.fromIsoDateTime("2019-04-15T11:00:58Z");


    public static final LocalDate START_OF_2016 = DateUtils.parseStringIntoLocalDate("20160101");

    public static final LocalDate END_OF_2016 = DateUtils.parseStringIntoLocalDate("20161231");

    public static final LocalDate START_OF_2017 = DateUtils.parseStringIntoLocalDate("20170101");

    public static final LocalDate END_OF_2017 = DateUtils.parseStringIntoLocalDate("20171231");

    public static final String START_OF_2018_STRING = "20180101";

    public static final String START_OF_2018_ISO_DATE_STRING = "2018-01-01";

    public static final LocalDate START_OF_2018 = DateUtils.parseStringIntoLocalDate(START_OF_2018_STRING);

    public static final String END_OF_2018_STRING = "20181231";

    public static final String END_OF_2019_STRING = "20191231";

    public static final String END_OF_2018_ISO_DATE_STRING = "2018-12-31";

    public static final LocalDate END_OF_2018 = DateUtils.parseStringIntoLocalDate(END_OF_2018_STRING);

    public static final String START_OF_2019_STRING = "20190101";

    public static final LocalDate START_OF_2019 = DateUtils.parseStringIntoLocalDate(START_OF_2019_STRING);

    public static final LocalDate END_OF_2019 = LocalDate.parse("2019-12-31");

    public static final LocalDate START_OF_2020 = LocalDate.parse("2020-01-01");

    public static final LocalDate END_OF_2020 = LocalDate.parse("2020-12-31");

    public static final LocalDate START_OF_2021 = LocalDate.parse("2021-01-01");

    public static final LocalDate END_OF_2021 = LocalDate.parse("2021-12-31");

    public static final LocalDate VALID_TO_FUTURE = LocalDate.parse("2018-12-31");

    public static final LocalDate VALID_FROM_FUTURE = LocalDate.parse("2019-01-01");

    public static final LocalDate VALID_TO_FAR_FUTURE = LocalDate.parse("2028-12-31");

    public static final LocalDate VALID_FROM_FAR_FUTURE = LocalDate.parse("2029-01-01");

    public static final LocalDate VALID_FROM_2 = DateUtils.parseStringIntoLocalDate("20170513");

    public static final String VALID_FROM_STORE_STRING = "20170810";

    public static final String VALID_FROM_STORE_ISO_DATE_STRING = "2017-08-10";

    public static final LocalDate VALID_FROM_STORE = DateUtils.parseStringIntoLocalDate(VALID_FROM_STORE_STRING);

    public static final String VALID_TO_STRING = "99991231";

    public static final LocalDate VALID_TO = DateUtils.parseStringIntoLocalDate(VALID_TO_STRING);

    public static final String VALID_TO_STORE_STRING = "20251231";

    public static final String VALID_TO_STORE_ISO_DATE_STRING = "2025-12-31";

    public static final LocalDate VALID_TO_STORE = DateUtils.parseStringIntoLocalDate(VALID_TO_STORE_STRING);

    public static final String END_OF_TIME_STRING = "99991231";

    public static final String END_OF_TIME_ISO_DATE_STRING = "9999-12-31";

    public static final LocalDate END_OF_TIME = DateUtils.parseStringIntoLocalDate(END_OF_TIME_STRING);

    public static final LocalDate VALID_TO_2 = LocalDate.parse("9999-12-30");


    public static final LocalDate VALID_FROM_DEACTIVATED_TPR1 = LocalDate.parse("2018-07-24");

    public static final LocalDate VALID_FROM_DEACTIVATED_TPR2 = LocalDate.parse("2019-05-01");

    public static final LocalDate VALID_FROM_DEACTIVATED_TPR3 = LocalDate.parse("2019-06-26");

    public static final LocalDate VALID_FROM_DEACTIVATED_TPR4 = LocalDate.parse("2019-05-07");

    public static final LocalDate VALID_FROM_DEACTIVATED_TPR5 = LocalDate.parse("2019-05-22");

    public static final LocalDate VALID_FROM_DEACTIVATED_TPR6 = LocalDate.parse("2019-07-31");


    public static final LocalDate VALID_FROM_DEACTIVATED_SC2_TPR1 = LocalDate.parse("2018-05-04");

    public static final LocalDate VALID_FROM_DEACTIVATED_SC2_TPR2 = LocalDate.parse("2019-04-02");

    public static final LocalDate VALID_FROM_DEACTIVATED_SC2_TPR3 = LocalDate.parse("2019-03-29");

    public static final LocalDate VALID_FROM_DEACTIVATED_SC2_TPR4 = LocalDate.parse("2019-04-16");

    public static final LocalDate VALID_TO_DEACTIVATED_SC2_TPR1 = LocalDate.parse("2019-03-28");

    public static final LocalDate VALID_TO_DEACTIVATED_SC2_TPR2 = LocalDate.parse("2019-04-15");


    public static final LocalDate VALID_TO_DEACTIVATED_TPR1 = LocalDate.parse("2019-04-30");

    public static final LocalDate VALID_TO_DEACTIVATED_TPR2 = LocalDate.parse("2019-06-25");

    public static final LocalDate VALID_TO_DEACTIVATED_TPR3 = LocalDate.parse("2019-05-21");

    public static final LocalDate VALID_TO_DEACTIVATED_TPR4 = LocalDate.parse("2019-07-30");

    public static final LocalDate VALID_TO_DEACTIVATED_TPR5 = LocalDate.parse("2019-05-06");

    public static final String ASSORTMENT_LIST_TYPE_C_AND_H = "A";

    public static final String PRODUCT_MISSING_PRICE_INFO = "Product missing price info";

    public static final String OOS_MESSAGE = "Message is out of sequence";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String NO_ACTIVE_UOM = "No active uom";

    private static final Instant CREATED_TIMESTAMP1 = InstantUtils.fromIsoDateTime("2018-03-05T07:01:13Z");




    public static final String AMOUNT = "30.00";

    public static final String FOODS_LAST_RETAIL_PRICE = "10.00";


    public static final String UOM_CONV_NUMERATOR = "12.00";

    public static final String UOM_CONV_DENOMINATOR = "1.00";

    public static final String AVERAGE_AMOUNT = "2.50";

    public static final String AVERAGE_AMOUNT1 = "30.00";

    public static final String AVERAGE_AMOUNT_ROUNDED = "16.67";

    public static final String AVERAGE_AMOUNT2 = "10.00";

    public static final String AMOUNT_TPR = "13.00";

    public static final String AMOUNT_MULTICURRENCY = "20.00";
    
    public static final String CURRENCY = "GBP";

    public static final String CURRENCY_EUR = "EUR";

    public static final String QUANTITY = "1";

    public static final String SITE_REFERENCE_ORGANISATION = "Z200";

    public static final String NODE_ID_ORGANISATION = "1000";

    public static final String SITE_REFERENCE_PRICE_LIST = "Z205";

    public static final String NODE_ID_PRICE_LIST = "05";

    public static final String SITE_REFERENCE_ZMSP_PRICE_LIST = "Z4A9";

    public static final String NODE_ID_ZMSP_PRICE_LIST = "A9";

    public static final String STORE_ID = "2148";

    public static final String STORE_ID_1 = "3148";

    public static final String GLN = "0010010010010";

    public static final String GLN_1 = "0020020020020";

    public static final String NODE_ID_STORE = "000000" + STORE_ID;

    public static final String SITE_REFERENCE_PRICE_LIST_WHOLESALE = "Z531";

    public static final String SITE_REFERENCE_PRICE_LIST_WHOLESALE_41 = "Z541";

    public static final String NODE_ID_PRICE_LIST_WHOLESALE = "31";

    public static final String NODE_ID_PRICE_LIST_WHOLESALE_41 = "41";

    public static final String EXCLUDED_PRICE_LIST = "Z250";

    public static final String PROMOTION = "0500033780";

    public static final String PROMOTION_2 = "0500033781";

    public static final String PROMOTION_DESC = "Test Description for I165 TPR fields";

    public static final String TPR_TYPE = "0001";

    public static final String TPR_DESC = "ExtraFree";

    public static final Boolean MARKDOWN_INDICATOR = false;

    public static final Boolean MARKDOWN_INDICATOR_TRUE = true;

    public static final String PROMOTION_DEACTIVATION_IND = "X";




    private PriceValues() {}

}
