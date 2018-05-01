package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

public final class PriceValues {

    private static final int SECONDS_IN_HOUR = 3600;

    public static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";

    public static final String MESSAGE_ID_STORE = "a6627ad380d611e7a52700001a761956";

    public static final String ARTICLE_NUMBER = "000000060121084006";

    private static final String CREATED_TIMESTAMP_STRING = "2017-05-12T07:01:13Z";

    public static final Instant CREATED_TIMESTAMP = InstantUtils.fromIsoDateTime(CREATED_TIMESTAMP_STRING);

    public static final Instant CREATED_TIMESTAMP_PAST = PriceValues.CREATED_TIMESTAMP.minusSeconds(SECONDS_IN_HOUR);

    public static final Instant CREATED_TIMESTAMP_FUTURE = PriceValues.CREATED_TIMESTAMP.plusSeconds(SECONDS_IN_HOUR);

    public static final Instant CREATED_TIMESTAMP_FUTURE_DAY = CREATED_TIMESTAMP.plus(Duration.ofDays(1));

    public static final Instant CREATED_TIMESTAMP_FAR_FUTURE = InstantUtils.fromIsoDateTime("2017-07-13T07:46:57");

    public static final Instant CREATED_TIMESTAMP_DIRC = InstantUtils.fromIsoDateTime("2017-06-20T08:26:11Z");

    public static final Instant CREATED_TIMESTAMP_DIRC_FUTURE_DAY = InstantUtils.fromIsoDateTime("2017-06-21T08:26:11Z");

    public static final Instant CREATED_TIMESTAMP_MULTIPLE_CURRENCIES = InstantUtils.fromIsoDateTime("2017-05-15T07:01:13Z");

    public static final String VALID_FROM_STRING = "20170512";

    public static final LocalDate VALID_FROM = DateUtils.parseStringIntoLocalDate(VALID_FROM_STRING);

    public static final String VALID_FROM_STORE_STRING = "20170810";

    public static final String VALID_FROM_STORE_ISO_DATE_STRING = "2017-08-10";

    public static final LocalDate VALID_FROM_STORE = DateUtils.parseStringIntoLocalDate(VALID_FROM_STORE_STRING);

    public static final String VALID_TO_STRING = "99991231";

    public static final LocalDate VALID_TO = DateUtils.parseStringIntoLocalDate(VALID_TO_STRING);

    public static final String VALID_TO_STORE_STRING = "20251231";

    public static final String VALID_TO_STORE_ISO_DATE_STRING = "2025-12-31";

    public static final LocalDate VALID_TO_STORE = DateUtils.parseStringIntoLocalDate(VALID_TO_STORE_STRING);

    public static final LocalDate END_OF_TIME = LocalDate.parse("9999-12-31");

    public static final String AMOUNT = "30.00";

    public static final String AMOUNT_MARKDOWN = "13.00";
    
    public static final String CURRENCY = "GBP";

    public static final String QUANTITY = "1";

    public static final String SITE_REFERENCE_ORGANISATION = "Z200";

    public static final String NODE_ID_ORGANISATION = "1000";

    public static final String SITE_REFERENCE_PRICE_LIST = "Z205";

    public static final String NODE_ID_PRICE_LIST = "05";

    public static final String NODE_ID_STORE = "0000002148";

    public static final String SITE_REFERENCE_PRICE_LIST_WHOLESALE = "Z531";

    public static final String NODE_ID_PRICE_LIST_WHOLESALE = "31";

    private PriceValues() {}

}
