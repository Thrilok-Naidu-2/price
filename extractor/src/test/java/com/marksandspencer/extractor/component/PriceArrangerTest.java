package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PeriodOfTimeFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

//TODO more test scenarios required here
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PriceArrangerTest {

    @InjectMocks
    private PriceArranger priceArranger;

    @Mock
    private PriceValidityDatesHandler priceValidityDatesHandler;

    private static PriceInfo PRICE_INFO_2018 = buildPriceInfo(PriceValues.START_OF_2018, PriceValues.END_OF_2018);

    private static PriceInfo PRICE_INFO_2019 = buildPriceInfo(PriceValues.START_OF_2019, PriceValues.END_OF_2019);

    private static PriceInfo PRICE_INFO_2020 = buildPriceInfo(PriceValues.START_OF_2020, PriceValues.END_OF_2020);

    private static PriceInfo DEACTIVATED_TPR_2018 = buildDeactivatedTpr(PriceValues.START_OF_2018, PriceValues.END_OF_2018, PriceValues.PROMOTION);

    private static PriceInfo DEACTIVATED_TPR_2019 = buildDeactivatedTpr(PriceValues.START_OF_2019, PriceValues.END_OF_2019, PriceValues.PROMOTION_2);

    private List<PriceInfo> lowPriorityPriceInfoList;

    private List<PriceInfo> highPriorityPriceInfoList;

    private boolean shouldKeepFutureTimeSlots = true;

    private List<PriceInfo> expected;

    @Test
    public void shouldArrangeNewPrice() {
        withLowPriorityPriceInfos(PRICE_INFO_2018);
        withHighPriorityPriceInfos(PRICE_INFO_2019);

        setKeepFutureTimeSlots(true);
        mockFreePeriodsOfTime(
                PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2018),
                PeriodOfTimeFactory.buildPeriodOfTimeUntilEndOfTime(PriceValues.START_OF_2020)
        );

        expect(PRICE_INFO_2018, PRICE_INFO_2019);

        assertActualIsAsExpected();
    }


    @Test
    public void shouldAddDeactivatedTprToExistingList() {
        withLowPriorityPriceInfos(DEACTIVATED_TPR_2018);
        withHighPriorityPriceInfos(DEACTIVATED_TPR_2019);

        expect(DEACTIVATED_TPR_2018, DEACTIVATED_TPR_2019);

        assertActualIsAsExpectedForDeactivatedTpr();
    }

    @Test
    public void shouldRemoveDuplicatedDeactivatedTprFromExistingList() {
        lowPriorityPriceInfoList = new ArrayList<>();
        lowPriorityPriceInfoList.add(DEACTIVATED_TPR_2018);
        withHighPriorityPriceInfos(DEACTIVATED_TPR_2018, DEACTIVATED_TPR_2019);

        expect(DEACTIVATED_TPR_2018, DEACTIVATED_TPR_2019);

        assertActualIsAsExpectedForDeactivatedTpr();
    }

    @Test
    // TODO Test is a little useless at the moment, as Mockito returns empty list for mocked method when not called
    // TODO with mocked params. This means the test passes.
    public void shouldArrangeNewPriceDeletingOldFuture() {
        withLowPriorityPriceInfos(PRICE_INFO_2018, PRICE_INFO_2019);
        withHighPriorityPriceInfos(PRICE_INFO_2018);

        setKeepFutureTimeSlots(false);
        mockFreePeriodsOfTime(PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017));

        expect(PRICE_INFO_2018);

        assertActualIsAsExpected();
    }

    @Test
    public void shouldArrangeNewPriceWithOverlapReplacingOldFuture() {
        final PriceInfo priceInfo2019To2020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2020)
                .build();

        withLowPriorityPriceInfos(PRICE_INFO_2018, priceInfo2019To2020);
        withHighPriorityPriceInfos(PRICE_INFO_2018, PRICE_INFO_2020);

        setKeepFutureTimeSlots(false);
        mockFreePeriodsOfTime(
                PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017),
                PeriodOfTimeFactory.buildPeriodOfTime(PriceValues.START_OF_2019, PriceValues.END_OF_2019)
        );

        expect(PRICE_INFO_2018, PRICE_INFO_2020);
        assertActualIsAsExpected();
    }

    @Test
    public void shouldArrangeNewPriceReplacingOldFuture() {

        withLowPriorityPriceInfos(PRICE_INFO_2018, PRICE_INFO_2019);
        withHighPriorityPriceInfos(PRICE_INFO_2018, PRICE_INFO_2020);

        setKeepFutureTimeSlots(false);
        mockFreePeriodsOfTime(
                PeriodOfTimeFactory.buildPeriodOfTimeFromStartOfTime(PriceValues.END_OF_2017)
        );

        expect(PRICE_INFO_2018, PRICE_INFO_2020);
        assertActualIsAsExpected();
    }

    private void withLowPriorityPriceInfos(final PriceInfo... priceInfos) {
        lowPriorityPriceInfoList = Arrays.asList(priceInfos);
    }

    private void withHighPriorityPriceInfos(final PriceInfo... priceInfos) {
        highPriorityPriceInfoList = Arrays.asList(priceInfos);
    }

    private void setKeepFutureTimeSlots(final boolean shouldKeepFutureTimeSlots) {
        this.shouldKeepFutureTimeSlots = shouldKeepFutureTimeSlots;
    }

    private void mockFreePeriodsOfTime(final PeriodOfTime... freePeriodsOfTime) {
        when(priceValidityDatesHandler.getTimePeriodsWithoutPrices(anyList(), anyBoolean())).thenReturn(Arrays.asList(freePeriodsOfTime));
    }

    private void expect(final PriceInfo... priceInfos) {
        expected = Arrays.asList(priceInfos);
    }

    private void assertActualIsAsExpected() {
        final List<PriceInfo> actual = priceArranger.mergePriceInfoLists(lowPriorityPriceInfoList, highPriorityPriceInfoList);
        assertThat(actual, is(expected));
    }

    private void assertActualIsAsExpectedForDeactivatedTpr() {
        final List<PriceInfo> actual = priceArranger.mergeDeactivatedTprs(lowPriorityPriceInfoList, highPriorityPriceInfoList);
        assertThat(actual, is(expected));
    }

    private static PriceInfo buildPriceInfo(final LocalDate fromDate, final LocalDate toDate) {
        return new PriceInfoBuilder()
                .validFrom(fromDate)
                .validTo(toDate)
                .build();
    }

    private static PriceInfo buildDeactivatedTpr(final LocalDate fromDate, final LocalDate toDate, String promotion) {
        return new PriceInfoBuilder()
                .validFrom(fromDate)
                .validTo(toDate)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .priceTypeCondition(PriceEnums.ConditionType.TPR)
                .promotion(promotion)
                .build();
    }
}
