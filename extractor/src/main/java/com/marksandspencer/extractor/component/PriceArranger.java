package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.datetime.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String OVERLAPPING_PRICES_FOUND_MESSAGE = "Overlapping prices updated in db  ";

    private static final String PRICE_INFO_MESSAGE = " PriceInfo :";

    @Autowired
    private PriceHelper priceHelper;


    public PriceArranger(PriceValidityDatesHandler priceValidityDatesHandler) {
        this.priceValidityDatesHandler = priceValidityDatesHandler;
    }

    public List<PriceInfo> mergePriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList) {
        final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        if (!highPriorityPriceInfoList.isEmpty()) {
            mergedPriceInfoList.addAll(highPriorityPriceInfoList);
            final List<PriceInfo> mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(lowPriorityPriceInfoList, highPriorityPriceInfoList, true);
            mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
            Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
        } else {
            mergedPriceInfoList.addAll(lowPriorityPriceInfoList);
        }
        return mergedPriceInfoList;
    }

    public List<PriceInfo> mergeDeactivatedTprs(final List<PriceInfo> existingDeacticatedTprs, List<PriceInfo> newDeactivatedTprs) {
        List<PriceInfo> mergedPriceInfos = new ArrayList<>();
        logger.info("existingDeacticatedTprs: {} & newDeactivatedTprs: {}", existingDeacticatedTprs, newDeactivatedTprs);

        if (newDeactivatedTprs != null && existingDeacticatedTprs != null) {
            logger.info("existingDeacticatedTprs size: {} & newDeactivatedTprs size: {} ", existingDeacticatedTprs.size(), newDeactivatedTprs.size());
            //remove duplicate promotion ids and retain only the ones from new message
            existingDeacticatedTprs.removeIf(e -> newDeactivatedTprs.stream().anyMatch(p -> p.getPromotion().equals(e.getPromotion())));
            mergedPriceInfos.addAll(existingDeacticatedTprs);
            mergedPriceInfos.addAll(newDeactivatedTprs);
        }
        return mergedPriceInfos;
    }

    public List<PriceInfo> mergeVka0PriceInfoLists(final List<PriceInfo> lowPriorityPriceInfoList, final List<PriceInfo> highPriorityPriceInfoList, final Instant createdTimeStamp, final boolean shouldKeepFutureTimeSlots, Instant existingTimeStamp, final List<PriceInfo> deactivatedTprList) {
        final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        List<PriceInfo> actualHighPriorityList;
        List<PriceInfo> mergedActualLowPriorityPriceInfoList;
        if (shouldKeepFutureTimeSlots && lowPriorityPriceInfoList.isEmpty() && !highPriorityPriceInfoList.isEmpty()) {
            actualHighPriorityList = highPriorityPriceInfoList.stream().filter(priceInfo -> !priceInfo.getReconciliationData().getLastUpdated().isBefore(existingTimeStamp)).collect(Collectors.toList());
            mergedActualLowPriorityPriceInfoList = lowPriorityPriceInfoList;
        } else if (shouldKeepFutureTimeSlots && !highPriorityPriceInfoList.isEmpty() && !lowPriorityPriceInfoList.isEmpty()) {
            Instant lowPriorityCreatedTimestamp = lowPriorityPriceInfoList.get(0).getReconciliationData().getLastUpdated();
            actualHighPriorityList = highPriorityPriceInfoList.stream().filter(priceInfo -> priceInfo.getReconciliationData().getLastUpdated().isAfter(lowPriorityCreatedTimestamp)).collect(Collectors.toList());
            final List<PriceInfo> actualLowPriorityList = highPriorityPriceInfoList.stream().filter(priceInfo -> !priceInfo.getReconciliationData().getLastUpdated().isAfter(lowPriorityCreatedTimestamp)).collect(Collectors.toList());
            mergedActualLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(actualLowPriorityList, lowPriorityPriceInfoList, shouldKeepFutureTimeSlots);

            mergedActualLowPriorityPriceInfoList.addAll(lowPriorityPriceInfoList);
            logger.info("Merging high and low priority promotions");

            Collections.sort(mergedActualLowPriorityPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
        } else {
            actualHighPriorityList = highPriorityPriceInfoList;
            mergedActualLowPriorityPriceInfoList = lowPriorityPriceInfoList;
        }
        List<PriceInfo> pastAndCurrentPromotionsInLowPriorityList;
        List<PriceInfo> futurePromotionsInLowPriorityList;
        if (shouldKeepFutureTimeSlots) {
            pastAndCurrentPromotionsInLowPriorityList = mergedActualLowPriorityPriceInfoList.stream().filter(priceInfo -> !DateUtils.parseLocalDateToInstant(priceInfo.getValidTo()).isAfter(createdTimeStamp)).collect(Collectors.toList());
            futurePromotionsInLowPriorityList = mergedActualLowPriorityPriceInfoList.stream().filter(priceInfo -> DateUtils.parseLocalDateToInstant(priceInfo.getValidTo()).isAfter(createdTimeStamp)).collect(Collectors.toList());

        } else {
            pastAndCurrentPromotionsInLowPriorityList = mergedActualLowPriorityPriceInfoList.stream().filter(priceInfo -> !DateUtils.parseLocalDateToInstant(priceInfo.getValidFrom()).isAfter(createdTimeStamp)).collect(Collectors.toList());
            futurePromotionsInLowPriorityList = mergedActualLowPriorityPriceInfoList.stream().filter(priceInfo -> DateUtils.parseLocalDateToInstant(priceInfo.getValidFrom()).isAfter(createdTimeStamp)).collect(Collectors.toList());

        }
        if (!actualHighPriorityList.isEmpty()) {
            mergedPriceInfoList.addAll(actualHighPriorityList);

            List<PriceInfo> promotionsMatchingWithHighPriorityList = futurePromotionsInLowPriorityList.stream().filter(priceInfo -> actualHighPriorityList.contains(priceInfo)).collect(Collectors.toList());
            promotionsMatchingWithHighPriorityList.addAll(pastAndCurrentPromotionsInLowPriorityList);

            final List<PriceInfo> mergedLowPriorityPriceInfoList = getDifferenceOfPriceInfoListsByValidityDates(promotionsMatchingWithHighPriorityList, actualHighPriorityList, shouldKeepFutureTimeSlots);

            mergedPriceInfoList.addAll(mergedLowPriorityPriceInfoList);
            Collections.sort(mergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
        } else {
            List<String> promotionIdsList = new ArrayList<>();
            if (!deactivatedTprList.isEmpty()) {
                promotionIdsList = deactivatedTprList.stream().map(priceInfo -> priceInfo.getPromotion()).collect(Collectors.toList());
            }
            final List<String> promotionsList = promotionIdsList;
            List<PriceInfo> updatedPastandCurrentPromotionsList = pastAndCurrentPromotionsInLowPriorityList.stream().filter(priceInfo -> !promotionsList.contains(priceInfo.getPromotion())).collect(Collectors.toList());
            mergedPriceInfoList.addAll(updatedPastandCurrentPromotionsList);
        }
        return mergedPriceInfoList;
    }

    private List<PriceInfo> getDifferenceOfPriceInfoListsByValidityDates(final List<PriceInfo> minuendPriceInfoList, final List<PriceInfo> subtrahendPriceInfoList, final boolean shouldKeepFutureTimeSlots) {
        final List<PeriodOfTime> unpricedTimePeriods = priceValidityDatesHandler.getTimePeriodsWithoutPrices(subtrahendPriceInfoList, shouldKeepFutureTimeSlots);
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
        final boolean nonOverlappingvalidFrom = (validFrom.isAfter(timePeriodStart) || validFrom.isEqual(timePeriodStart)) && (validFrom.isBefore(timePeriodEnd) || validFrom.isEqual(timePeriodEnd));
        final boolean nonOverlappingvalidTo = (validTo.isAfter(timePeriodStart) || validTo.isEqual(timePeriodStart)) && (validTo.isBefore(timePeriodEnd) || validTo.isEqual(timePeriodEnd));
        if (nonOverlappingvalidFrom && nonOverlappingvalidTo) {
            return priceInfo;
        }
//        logger.info("Overlapping prices updated in db ");
//        logger.warn(OVERLAPPING_PRICES_FOUND_MESSAGE + priceInfo.getConditionTypeSap() + PRICE_INFO_MESSAGE + priceInfo.getValidFrom()
//                + " " + priceInfo.getValidTo() + " ");
        return null;
    }

}
