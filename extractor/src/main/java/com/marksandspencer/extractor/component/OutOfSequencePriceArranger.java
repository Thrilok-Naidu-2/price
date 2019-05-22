package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.utils.datetime.DateUtils;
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
public class OutOfSequencePriceArranger {

    @Autowired
    private PriceValidityDatesHandler priceValidityDatesHandler;

    public OutOfSequencePriceArranger(PriceValidityDatesHandler priceValidityDatesHandler) {
        this.priceValidityDatesHandler = priceValidityDatesHandler;
    }

//	public List<PriceInfo> mergePriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList, final ReconciliationData reconciliationData, final boolean shouldMergeLowPriorityPricesIntoFuture) {
//		final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
//		if (!highPriorityPriceInfoList.isEmpty()) {
//			mergedPriceInfoList.addAll(highPriorityPriceInfoList);
//			final List<PriceInfo> mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(lowPriorityPriceInfoList, highPriorityPriceInfoList, reconciliationData, shouldMergeLowPriorityPricesIntoFuture);
//			mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
//			Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
//		} else {
//			mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
//		}
//		return mergedPriceInfoList;
//	}

    public List<PriceInfo> mergePriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList, final ReconciliationData reconciliationData) {
        final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        if (lowPriorityPriceInfoList.isEmpty()) {
            mergedPriceInfoList.addAll(highPriorityPriceInfoList);

        } else if (highPriorityPriceInfoList.isEmpty()) {
            mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
        } else {


            final List<PriceInfo> futureHighPriorityList = highPriorityPriceInfoList.stream().filter(priceInfo -> priceInfo.getReconciliationData().getLastUpdated().isAfter(lowPriorityPriceInfoList.get(0).getReconciliationData().getLastUpdated())).collect(Collectors.toList());
            final List<PriceInfo> pastHighPriorityList = highPriorityPriceInfoList.stream().filter(priceInfo -> priceInfo.getReconciliationData().getLastUpdated().isBefore(lowPriorityPriceInfoList.get(0).getReconciliationData().getLastUpdated())).collect(Collectors.toList());
            final List<PriceInfo> currentHighPriorityList = highPriorityPriceInfoList.stream().filter(priceInfo -> priceInfo.getReconciliationData().getLastUpdated().equals(lowPriorityPriceInfoList.get(0).getReconciliationData().getLastUpdated())).collect(Collectors.toList());
            if (!currentHighPriorityList.isEmpty()) {
                final List<PriceInfo> lowPriorityFilteredByMatchingLastUpdatedList = lowPriorityPriceInfoList.stream().filter(priceInfo -> priceInfo.getReconciliationData().getLastUpdated().equals(currentHighPriorityList.get(0).getReconciliationData().getLastUpdated())).collect(Collectors.toList());
                lowPriorityPriceInfoList.removeAll(lowPriorityFilteredByMatchingLastUpdatedList);

            }
            final List<PriceInfo> modifiedHighPriorityList = new ArrayList<>();
            modifiedHighPriorityList.addAll(pastHighPriorityList);
            //modifiedHighPriorityList.addAll(currentHighPriorityList);
            mergedPriceInfoList.addAll(futureHighPriorityList);
            mergedPriceInfoList.addAll(currentHighPriorityList);
            List<PriceInfo> mergedLowPriorityPriceInfoList = new ArrayList<>();
            if (!lowPriorityPriceInfoList.isEmpty() && !modifiedHighPriorityList.isEmpty()) {
                mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(modifiedHighPriorityList, lowPriorityPriceInfoList, true);
                mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
            } else {
//				if (!lowPriorityPriceInfoList.isEmpty() ) {
//					mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
//				}
                if (!modifiedHighPriorityList.isEmpty()) {
                    mergedPriceInfoList.addAll(modifiedHighPriorityList);
                }
            }
            if (futureHighPriorityList.isEmpty()) {
                mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
            } else {
                mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(lowPriorityPriceInfoList, futureHighPriorityList, reconciliationData, true);
                mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
            }

            Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);

        }
        return mergedPriceInfoList;
    }

    public List<PriceInfo> mergeVka0PriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList, final Instant createdTimeStamp) {
        final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        List<PriceInfo> pastAndCurrentPromotionsInLowPriorityList = lowPriorityPriceInfoList.stream().filter(priceInfo -> !DateUtils.parseLocalDateToInstant(priceInfo.getValidFrom()).isAfter(createdTimeStamp)).collect(Collectors.toList());
        if (!highPriorityPriceInfoList.isEmpty()) {
            mergedPriceInfoList.addAll(highPriorityPriceInfoList);
            List<PriceInfo> futurePromotionsInLowPriorityList = lowPriorityPriceInfoList.stream().filter(priceInfo -> DateUtils.parseLocalDateToInstant(priceInfo.getValidFrom()).isAfter(createdTimeStamp)).collect(Collectors.toList());

            List<PriceInfo> promotionsMatchingWithHighPriorityList = futurePromotionsInLowPriorityList.stream().filter(priceInfo -> highPriorityPriceInfoList.contains(priceInfo)).collect(Collectors.toList());
            promotionsMatchingWithHighPriorityList.addAll(pastAndCurrentPromotionsInLowPriorityList);

            final List<PriceInfo> mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(promotionsMatchingWithHighPriorityList, highPriorityPriceInfoList, true);
            mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
            Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
        } else {
            mergedPriceInfoList.addAll(pastAndCurrentPromotionsInLowPriorityList);
        }
        return mergedPriceInfoList;
    }

    //	public List<PriceInfo> mergePriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList, final boolean shouldKeepFutureLowPriorityPrices) {
//		final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
//		if (!highPriorityPriceInfoList.isEmpty()) {
//			mergedPriceInfoList.addAll(highPriorityPriceInfoList);
//			final List<PriceInfo> mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(lowPriorityPriceInfoList, highPriorityPriceInfoList, shouldKeepFutureLowPriorityPrices);
//			mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
//			Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
//		} else {
//			mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
//		}
//		return mergedPriceInfoList;
//	}

    private List<PriceInfo> getDifferenceOfPriceInfoListsByValidityDates(final List<PriceInfo> minuendPriceInfoList, final List<PriceInfo> subtrahendPriceInfoList, final ReconciliationData reconciliationData, final boolean shouldMergeLowPriorityPricesIntoFuture) {
        final List<PeriodOfTime> unpricedTimePeriods = priceValidityDatesHandler.getTimePeriodsWithoutPrices(subtrahendPriceInfoList, shouldMergeLowPriorityPricesIntoFuture);
        final List<PriceInfo> mergedPriceInfoList = slotPriceInfoValidityDatesIntoTimePeriods(minuendPriceInfoList, unpricedTimePeriods, reconciliationData);
        return mergedPriceInfoList;
    }

    private List<PriceInfo> getDifferenceOfPriceInfoListsByValidityDates(final List<PriceInfo> minuendPriceInfoList, final List<PriceInfo> subtrahendPriceInfoList, final boolean shouldMergeLowPriorityPricesIntoFuture) {
        final List<PeriodOfTime> unpricedTimePeriods = priceValidityDatesHandler.getTimePeriodsWithoutPrices(subtrahendPriceInfoList, shouldMergeLowPriorityPricesIntoFuture);
        final List<PriceInfo> mergedPriceInfoList = slotPriceInfoValidityDatesIntoTimePeriods(minuendPriceInfoList, unpricedTimePeriods);
        return mergedPriceInfoList;
    }

    private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final List<PriceInfo> priceInfoList, final List<PeriodOfTime> timePeriodList, final ReconciliationData reconciliationData) {
        return priceInfoList.stream().map(priceInfo -> slotPriceInfoValidityDatesIntoTimePeriods(priceInfo, timePeriodList, reconciliationData)).flatMap(slottedPriceInfoList -> slottedPriceInfoList.stream()).collect(Collectors.toList());
    }

    private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final List<PriceInfo> priceInfoList, final List<PeriodOfTime> timePeriodList) {
        return priceInfoList.stream().map(priceInfo -> slotPriceInfoValidityDatesIntoTimePeriods(priceInfo, timePeriodList, priceInfo.getReconciliationData())).flatMap(slottedPriceInfoList -> slottedPriceInfoList.stream()).collect(Collectors.toList());
    }

    private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final PriceInfo priceInfo, final List<PeriodOfTime> timePeriodList, final ReconciliationData reconciliationData) {
        return timePeriodList.stream().map(timePeriod -> slotPriceInfoValidityDatesIntoTimePeriod(priceInfo, timePeriod, reconciliationData)).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private PriceInfo slotPriceInfoValidityDatesIntoTimePeriod(final PriceInfo priceInfo, final PeriodOfTime timePeriod, final ReconciliationData reconciliationData) {
        final LocalDate timePeriodStart = timePeriod.getStart();
        final LocalDate timePeriodEnd = timePeriod.getEnd();
        final LocalDate validFrom = priceInfo.getValidFrom();
        final LocalDate validTo = priceInfo.getValidTo();
        final boolean nonOverlappingvalidFrom = (validFrom.isAfter(timePeriodStart) || validFrom.isEqual(timePeriodStart)) && (validFrom.isBefore(timePeriodEnd) || validFrom.isEqual(timePeriodEnd));
        final boolean nonOverlappingvalidTo = (validTo.isAfter(timePeriodStart) || validTo.isEqual(timePeriodStart)) && (validTo.isBefore(timePeriodEnd) || validTo.isEqual(timePeriodEnd));
        if (nonOverlappingvalidFrom && nonOverlappingvalidTo) {
            priceInfo.setReconciliationData(reconciliationData);
            return priceInfo;
        }
        return null;
    }

}
