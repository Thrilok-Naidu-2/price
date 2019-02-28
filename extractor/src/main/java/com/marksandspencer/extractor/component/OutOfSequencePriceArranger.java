package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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

	public List<PriceInfo> mergePriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList, final ReconciliationData reconciliationData, final boolean shouldMergeLowPriorityPricesIntoFuture) {
		final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
		if (!highPriorityPriceInfoList.isEmpty()) {
			mergedPriceInfoList.addAll(highPriorityPriceInfoList);
			final List<PriceInfo> mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(lowPriorityPriceInfoList, highPriorityPriceInfoList, reconciliationData, shouldMergeLowPriorityPricesIntoFuture);
			mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
			Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		} else {
			mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
		}
		return mergedPriceInfoList;
	}

	private List<PriceInfo> getDifferenceOfPriceInfoListsByValidityDates(final List<PriceInfo> minuendPriceInfoList, final List<PriceInfo> subtrahendPriceInfoList, final ReconciliationData reconciliationData, final boolean shouldMergeLowPriorityPricesIntoFuture) {
		final List<PeriodOfTime> unpricedTimePeriods = priceValidityDatesHandler.getTimePeriodsWithoutPrices(subtrahendPriceInfoList, shouldMergeLowPriorityPricesIntoFuture);
		final List<PriceInfo> mergedPriceInfoList = slotPriceInfoValidityDatesIntoTimePeriods(minuendPriceInfoList, unpricedTimePeriods, reconciliationData);
		return mergedPriceInfoList;
	}

	private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final List<PriceInfo> priceInfoList, final List<PeriodOfTime> timePeriodList, final ReconciliationData reconciliationData) {
		return priceInfoList.stream().map(priceInfo -> slotPriceInfoValidityDatesIntoTimePeriods(priceInfo, timePeriodList, reconciliationData)).flatMap(slottedPriceInfoList -> slottedPriceInfoList.stream()).collect(Collectors.toList());
	}

	private List<PriceInfo> slotPriceInfoValidityDatesIntoTimePeriods(final PriceInfo priceInfo, final List<PeriodOfTime> timePeriodList, final ReconciliationData reconciliationData) {
		return timePeriodList.stream().map(timePeriod -> slotPriceInfoValidityDatesIntoTimePeriod(priceInfo, timePeriod, reconciliationData)).filter(Objects::nonNull).collect(Collectors.toList());
	}

//	private PriceInfo slotPriceInfoValidityDatesIntoTimePeriod(final PriceInfo priceInfo, final PeriodOfTime timePeriod, final ReconciliationData reconciliationData) {
//		final LocalDate timePeriodStart = timePeriod.getStart();
//		final LocalDate timePeriodEnd = timePeriod.getEnd();
//		final LocalDate validFrom = priceInfo.getValidFrom();
//		final LocalDate validTo = priceInfo.getValidTo();
//		LocalDate updatedValidFrom = null;
//		LocalDate updatedValidTo = null;
//
//		if (validFrom.isBefore(timePeriodStart) || validFrom.equals(timePeriodStart)) {
//			if (validTo.isAfter(timePeriodStart)) {
//				updatedValidFrom = timePeriodStart;
//				updatedValidTo = validTo.isAfter(timePeriodEnd) ? timePeriodEnd : validTo;
//			}
//		} else if (validFrom.isBefore(timePeriodEnd) || validFrom.equals(timePeriodEnd)) {
//
//			updatedValidFrom = validFrom;
//			updatedValidTo = validTo.isBefore(timePeriodEnd) ? validTo : timePeriodEnd;
//		}
//
//		PriceInfo newPriceInfo = null;
//
//		if (updatedValidFrom != null && updatedValidTo != null) {
//			newPriceInfo = PriceInfoFactory.createPriceInfo(priceInfo, updatedValidFrom, updatedValidTo);
//		}
//
//
//		if (newPriceInfo != null && !priceInfo.equals(newPriceInfo)) {
//			newPriceInfo.setReconciliationData(reconciliationData);
//		}
//		return newPriceInfo;
//	}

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
