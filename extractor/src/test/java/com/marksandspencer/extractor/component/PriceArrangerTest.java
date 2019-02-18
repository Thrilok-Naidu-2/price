package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PeriodOfTimeFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PriceArrangerTest {

    @InjectMocks
    private PriceArranger priceArranger;

    @Mock
    private PriceValidityDatesHandler priceValidityDatesHandler;

    @Test
    public void shouldArrangeNewPrice() {
        final PriceInfo priceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .build();
        final List<PriceInfo> lowPriorityPriceInfoList = Arrays.asList(priceInfo);

        final PriceInfo priceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .build();
        final List<PriceInfo> highPriorityPriceInfoList = Arrays.asList(priceInfo2);

        final PeriodOfTime periodOfTime1 = PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2018);
        final PeriodOfTime periodOfTime2 = PeriodOfTimeFactory.buildPeriodOfTimeUntilEndOfTime(PriceValues.START_OF_2020);
        final List<PeriodOfTime> freePeriodsOfTime = Arrays.asList(periodOfTime1, periodOfTime2);

        when(priceValidityDatesHandler.getTimePeriodsWithoutPrices(highPriorityPriceInfoList, true)).thenReturn(freePeriodsOfTime);

        final List<PriceInfo> expected = Arrays.asList(priceInfo, priceInfo2);
        final List<PriceInfo> actual = priceArranger.mergePriceInfoLists(lowPriorityPriceInfoList, highPriorityPriceInfoList, true);

        assertThat(actual, is(expected));
    }

    @Test
    // TODO Test is a little useless at the moment, as Mockito returns empty list for mocked method when not called
    // TODO with mocked params. This means the test passes.
    public void shouldArrangeNewPriceOverwritingFuture() {

        final PriceInfo priceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .build();
        final List<PriceInfo> lowPriorityPriceInfoList = Arrays.asList(priceInfo);

        final PriceInfo priceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .build();
        final List<PriceInfo> highPriorityPriceInfoList = Arrays.asList(priceInfo2);

        final PeriodOfTime periodOfTime = PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017);
        final List<PeriodOfTime> freePeriodsOfTime = Arrays.asList(periodOfTime);

        when(priceValidityDatesHandler.getTimePeriodsWithoutPrices(highPriorityPriceInfoList, false)).thenReturn(freePeriodsOfTime);

        final List<PriceInfo> expected = Arrays.asList(priceInfo2);
        final List<PriceInfo> actual = priceArranger.mergePriceInfoLists(lowPriorityPriceInfoList, highPriorityPriceInfoList, false);

        assertThat(actual, is(expected));
    }
}
