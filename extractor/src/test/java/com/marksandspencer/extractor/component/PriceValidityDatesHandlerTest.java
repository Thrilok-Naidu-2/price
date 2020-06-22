package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PeriodOfTimeFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

@DisplayName("Price Validity Dates Handler Test")
public class PriceValidityDatesHandlerTest {

    private static PriceInfo PRICE_INFO_2018 = buildPriceInfo(PriceValues.START_OF_2018, PriceValues.END_OF_2018);

    private static PriceInfo PRICE_INFO_2019 = buildPriceInfo(PriceValues.START_OF_2019, PriceValues.END_OF_2019);

    private static PriceInfo PRICE_INFO_2020 = buildPriceInfo(PriceValues.START_OF_2020, PriceValues.END_OF_2020);

    private PriceValidityDatesHandler priceValidityDatesHandler = new PriceValidityDatesHandler();

    private List<PriceInfo> priceInfoList;

    private boolean shouldKeepFutureTimeSlots = true;

    private List<PeriodOfTime> expected;

    @Test
    @DisplayName("Should Get Time Periods Without Prices For Single Price Info")
    public void shouldGetTimePeriodsWithoutPricesForSinglePriceInfo() {
        forPriceInfos(PRICE_INFO_2018);
        setKeepFutureTimeSlots(true);
        expect(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017), PeriodOfTimeFactory.buildPeriodOfTimeUntilEndOfTime(PriceValues.START_OF_2019));
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Get Past Time Periods Without Prices For Single Price Info")
    public void shouldGetPastTimePeriodsWithoutPricesForSinglePriceInfo() {
        forPriceInfos(PRICE_INFO_2018);
        setKeepFutureTimeSlots(false);
        expect(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017));
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Get Time Periods Without Prices For Contiguous Price Infos")
    public void shouldGetTimePeriodsWithoutPricesForContiguousPriceInfos() {
        forPriceInfos(PRICE_INFO_2018, PRICE_INFO_2019);
        setKeepFutureTimeSlots(true);
        expect(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017), PeriodOfTimeFactory.buildPeriodOfTimeUntilEndOfTime(PriceValues.START_OF_2020));
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Get Past Time Periods Without Prices For Contiguous Price Infos")
    public void shouldGetPastTimePeriodsWithoutPricesForContiguousPriceInfos() {
        forPriceInfos(PRICE_INFO_2018, PRICE_INFO_2019);
        setKeepFutureTimeSlots(false);
        expect(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017));
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Get Time Periods Without Prices For Non Contiguous Price Infos")
    public void shouldGetTimePeriodsWithoutPricesForNonContiguousPriceInfos() {
        forPriceInfos(PRICE_INFO_2018, PRICE_INFO_2020);
        setKeepFutureTimeSlots(true);
        expect(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017), PeriodOfTimeFactory.buildPeriodOfTime(PriceValues.START_OF_2019, PriceValues.END_OF_2019), PeriodOfTimeFactory.buildPeriodOfTimeUntilEndOfTime(PriceValues.START_OF_2021));
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Get Past Time Periods Without Prices For Non Contiguous Price Infos")
    public void shouldGetPastTimePeriodsWithoutPricesForNonContiguousPriceInfos() {
        forPriceInfos(PRICE_INFO_2018, PRICE_INFO_2020);
        setKeepFutureTimeSlots(false);
        expect(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017));
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Get Time Periods Without Prices For Unsorted Price Infos")
    public void shouldGetTimePeriodsWithoutPricesForUnsortedPriceInfos() {
        forPriceInfos(PRICE_INFO_2019, PRICE_INFO_2018);
        setKeepFutureTimeSlots(true);
        expect(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017), PeriodOfTimeFactory.buildPeriodOfTimeUntilEndOfTime(PriceValues.START_OF_2020));
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Get Past Time Periods Without Prices For Unsorted Price Infos")
    public void shouldGetPastTimePeriodsWithoutPricesForUnsortedPriceInfos() {
        forPriceInfos(PRICE_INFO_2019, PRICE_INFO_2018);
        setKeepFutureTimeSlots(false);
        expect(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017));
        assertActualIsAsExpected();
    }

    private void forPriceInfos(final PriceInfo... priceInfos) {
        priceInfoList = Arrays.asList(priceInfos);
    }

    private void setKeepFutureTimeSlots(final boolean shouldKeepFutureTimeSlots) {
        this.shouldKeepFutureTimeSlots = shouldKeepFutureTimeSlots;
    }

    private void expect(final PeriodOfTime... periodsOfTime) {
        expected = Arrays.asList(periodsOfTime);
    }

    private void assertActualIsAsExpected() {
        final List<PeriodOfTime> actual = priceValidityDatesHandler.getTimePeriodsWithoutPrices(priceInfoList, shouldKeepFutureTimeSlots);
        assertThat(actual, is(expected));
    }

    private static PriceInfo buildPriceInfo(final LocalDate fromDate, final LocalDate toDate) {
        return new PriceInfoBuilder().validFrom(fromDate).validTo(toDate).build();
    }
}
