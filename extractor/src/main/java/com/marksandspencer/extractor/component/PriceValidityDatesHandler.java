package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class PriceValidityDatesHandler {

    private static final LocalDate START_DATE = LocalDate.parse("2000-01-01");

    private static final LocalDate END_OF_TIME = LocalDate.parse("9999-12-31");

    public List<PeriodOfTime> getTimePeriodsWithoutPrices(final List<PriceInfo> priceInfoList, final boolean shouldKeepFutureTimeSlots) {
        sortPriceInfoList(priceInfoList);
        return shouldKeepFutureTimeSlots ? getTimePeriodsWithoutPrices(priceInfoList) : getFirstTimePeriodWithoutPrices(priceInfoList);
    }

    private List<PeriodOfTime> getTimePeriodsWithoutPrices(final List<PriceInfo> priceInfoList) {
        final List<PeriodOfTime> unpricedTimePeriodList = new ArrayList<>();
        PriceInfo previousPriceInfo = null;
        for (final PriceInfo priceInfo : priceInfoList) {
            final PeriodOfTime unpricedTimePeriod = getTimePeriodBetweenPriceInfos(previousPriceInfo, priceInfo);
            if (unpricedTimePeriod != null) {
                unpricedTimePeriodList.add(unpricedTimePeriod);
            }
            previousPriceInfo = priceInfo;
        }
        if (!previousPriceInfo.getValidTo().equals(END_OF_TIME)) {
            final PeriodOfTime toTheEndOfTime = new PeriodOfTime(previousPriceInfo.getValidTo().plusDays(1), END_OF_TIME);
            unpricedTimePeriodList.add(toTheEndOfTime);
        }
        return unpricedTimePeriodList;
    }

    private List<PeriodOfTime> getFirstTimePeriodWithoutPrices(final List<PriceInfo> priceInfoList) {
        final List<PeriodOfTime> unpricedTimePeriodList = new ArrayList<>();
        if (priceInfoList != null && !priceInfoList.isEmpty()) {
            unpricedTimePeriodList.add(buildStartingTimePeriod(priceInfoList.get(0)));
        }
        return unpricedTimePeriodList;
    }

    private PeriodOfTime getTimePeriodBetweenPriceInfos(final PriceInfo priceInfo1, final PriceInfo priceInfo2) {
        return priceInfo1 == null ? buildStartingTimePeriod(priceInfo2) : calculateTimePeriodBetweenPriceInfos(priceInfo1, priceInfo2);
    }

    private PeriodOfTime buildStartingTimePeriod(final PriceInfo priceInfo) {
        return new PeriodOfTime(START_DATE, priceInfo.getValidFrom().minusDays(1));
    }

    private PeriodOfTime calculateTimePeriodBetweenPriceInfos(final PriceInfo priceInfo1, final PriceInfo priceInfo2) {
        final LocalDate firstPriceInfoEndDate = priceInfo1.getValidTo();
        final LocalDate secondPriceInfoStartDate = priceInfo2.getValidFrom();
        if (!areAdjacentDates(firstPriceInfoEndDate, secondPriceInfoStartDate)) {
            return new PeriodOfTime(firstPriceInfoEndDate.plusDays(1), secondPriceInfoStartDate.minusDays(1));
        } else {
            return null;
        }
    }

    private boolean areAdjacentDates(final LocalDate date1, final LocalDate date2) {
        return date1.plusDays(1).equals(date2);
    }

    private void sortPriceInfoList(final List<PriceInfo> priceInfoList) {
        Collections.sort(priceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
    }

}
