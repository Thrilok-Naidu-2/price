package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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

    public List<PriceInfo> mergePriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList) {
        final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        if (!highPriorityPriceInfoList.isEmpty()) {
            mergedPriceInfoList.addAll(highPriorityPriceInfoList);
            final List<PriceInfo> mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(lowPriorityPriceInfoList, highPriorityPriceInfoList);
            mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
            Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
        } else {
            mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
        }
        return mergedPriceInfoList;
    }

    private List<PriceInfo> getDifferenceOfPriceInfoListsByValidityDates(final List<PriceInfo> minuendPriceInfoList, final List<PriceInfo> subtrahendPriceInfoList) {
        final List<PeriodOfTime> unpricedTimePeriods = priceValidityDatesHandler.getTimePeriodsWithoutPrices(subtrahendPriceInfoList);
        final List<PriceInfo> mergedPriceInfoList = slotPriceInfoValidityDatesIntoTimePeriods(minuendPriceInfoList, unpricedTimePeriods);
        return mergedPriceInfoList;
    }

    private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final List<PriceInfo> priceInfoList, final List<PeriodOfTime> timePeriodList) {
        return priceInfoList.stream().map(priceInfo -> slotPriceInfoValidityDatesIntoTimePeriods(priceInfo, timePeriodList)).flatMap(slottedPriceInfoList -> slottedPriceInfoList.stream()).collect(Collectors.toList());
    }

    private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final PriceInfo priceInfo, final List<PeriodOfTime> timePeriodList) {
        return timePeriodList.stream().map(timePeriod -> slotPriceInfoValidityDatesIntoTimePeriod(priceInfo, timePeriod)).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private PriceInfo slotPriceInfoValidityDatesIntoTimePeriod(final PriceInfo priceInfo, final PeriodOfTime timePeriod) {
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
        } else if (validFrom.isBefore(timePeriodEnd)) {
            updatedValidFrom = validFrom;
            updatedValidTo = validTo.isBefore(timePeriodEnd) ? validTo : timePeriodEnd;
        }

        PriceInfo newPriceInfo = null;

        if (updatedValidFrom != null && updatedValidTo != null) {
            newPriceInfo = new PriceInfo();
            newPriceInfo.setUnitQty(priceInfo.getUnitQty());
            newPriceInfo.setLastUpdated(priceInfo.getLastUpdated());
            newPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
            newPriceInfo.setAmount(priceInfo.getAmount());
            newPriceInfo.setConditionType(priceInfo.getConditionType());
            newPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
            newPriceInfo.setMessageId(priceInfo.getMessageId());
            newPriceInfo.setValidFrom(updatedValidFrom);
            newPriceInfo.setValidTo(updatedValidTo);
        }

        return newPriceInfo;
    }

}
