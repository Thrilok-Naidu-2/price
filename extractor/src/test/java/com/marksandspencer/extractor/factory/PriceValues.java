package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.time.Instant;
import java.time.LocalDate;

public final class PriceValues {

    public static final String ARTICLE_NUMBER = "000000060121084006";

    private static final String CREATED_TIMESTAMP_STRING = "2017-05-12T07:01:13Z";

    public static final Instant CREATED_TIMESTAMP = InstantUtils.fromIsoDateTime(CREATED_TIMESTAMP_STRING);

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

    public static final String NODE_ID_ORGANISATION = "1000";

    public static final String NODE_ID_PRICE_LIST = "05";

    public static final String NODE_ID_STORE = "0000002148";

    public static final String SITE_REFERENCE_ORGANISATION = "Z200";

    public static final String SITE_REFERENCE_PRICE_LIST = "Z205";

    public static final String UNIT_TYPE_CODE_CW = "CW";

    public static final String UNIT_TYPE_CODE_SL = "SL";

    private PriceValues() {}

}
