package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

public final class PriceValues {

    public static final String START_OF_2018_STRING = "20180101";

    public static final LocalDate START_OF_2018 = DateUtils.parseStringIntoLocalDate(START_OF_2018_STRING);

    public static final String VALID_TO_STRING = "99991231";

    public static final LocalDate VALID_TO = DateUtils.parseStringIntoLocalDate(VALID_TO_STRING);

    public static final String AVERAGE_AMOUNT = "2.50";

    private PriceValues() {}

}
