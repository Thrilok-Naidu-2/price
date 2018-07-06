package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceInfoFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class PriceArranger {

    @Autowired
    private PriceValidityDatesHandler priceValidityDatesHandler;

    public List<PriceInfo> mergePriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList, final String messageId, final Instant lastUpdated) {
        final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        if (!highPriorityPriceInfoList.isEmpty()) {
            mergedPriceInfoList.addAll(highPriorityPriceInfoList);
            final List<PriceInfo> mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(lowPriorityPriceInfoList, highPriorityPriceInfoList, messageId, lastUpdated);
            mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
            Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
        } else {
            mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
            //TO set old message id and timestamp
        }
        return mergedPriceInfoList;
    }

    private List<PriceInfo> getDifferenceOfPriceInfoListsByValidityDates(final List<PriceInfo> minuendPriceInfoList, final List<PriceInfo> subtrahendPriceInfoList, final String messageId, final Instant lastUpdated) {
        final List<PeriodOfTime> unpricedTimePeriods = priceValidityDatesHandler.getTimePeriodsWithoutPrices(subtrahendPriceInfoList);
        final List<PriceInfo> mergedPriceInfoList = slotPriceInfoValidityDatesIntoTimePeriods(minuendPriceInfoList, unpricedTimePeriods, messageId, lastUpdated);
        return mergedPriceInfoList;
    }

    private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final List<PriceInfo> priceInfoList, final List<PeriodOfTime> timePeriodList, final String messageId, final Instant lastUpdated) {
        return priceInfoList.stream().map(priceInfo -> slotPriceInfoValidityDatesIntoTimePeriods(priceInfo, timePeriodList, messageId, lastUpdated)).flatMap(slottedPriceInfoList -> slottedPriceInfoList.stream()).collect(Collectors.toList());
    }

    private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final PriceInfo priceInfo, final List<PeriodOfTime> timePeriodList, final String messageId, final Instant lastUpdated) {
        return timePeriodList.stream().map(timePeriod -> slotPriceInfoValidityDatesIntoTimePeriod(priceInfo, timePeriod, messageId, lastUpdated)).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private PriceInfo slotPriceInfoValidityDatesIntoTimePeriod(final PriceInfo priceInfo, final PeriodOfTime timePeriod, final String messageId, final Instant lastUpdated) {
        final LocalDate timePeriodStart = timePeriod.getStart();
        final LocalDate timePeriodEnd = timePeriod.getEnd();
        final LocalDate validFrom = priceInfo.getValidFrom();
        final LocalDate validTo = priceInfo.getValidTo();
        LocalDate updatedValidFrom = null;
        LocalDate updatedValidTo = null;

        if (validFrom.isBefore(timePeriodStart) || validFrom.equals(timePeriodStart)) {
            if (validTo.isAfter(timePeriodStart)) {
                updatedValidFrom = timePeriodStart;
                updatedValidTo = validTo.isAfter(timePeriodEnd) ? timePeriodEnd : validTo;
            }
        } else if (validFrom.isBefore(timePeriodEnd) || validFrom.equals(timePeriodEnd)) {
            updatedValidFrom = validFrom;
            updatedValidTo = validTo.isBefore(timePeriodEnd) ? validTo : timePeriodEnd;
        }

        PriceInfo newPriceInfo = null;

        if (updatedValidFrom != null && updatedValidTo != null) {
            newPriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, updatedValidFrom, updatedValidTo);
        }


        //Here is the place to set old message id and timestamp if no change in price info dates
        if (!isPriceUnchanged(priceInfo, newPriceInfo)) {
//            newPriceInfo.setLastUpdated();
//            newPriceInfo.setMessageId();
//        }
//        else{
            newPriceInfo.setLastUpdated(lastUpdated);
            newPriceInfo.setMessageId(messageId);
        }
        return newPriceInfo;
    }

    private boolean isPriceUnchanged(final PriceInfo priceInfo, final PriceInfo newPriceInfo) {
        if (newPriceInfo == null) {
            return true;
        } else {
            return newPriceInfo.getValidFrom().equals(priceInfo.getValidFrom()) && newPriceInfo.getValidTo().equals(priceInfo.getValidTo());
        }
    }

}
