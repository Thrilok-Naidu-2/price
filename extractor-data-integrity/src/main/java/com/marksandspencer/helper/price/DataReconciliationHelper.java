package com.marksandspencer.helper.price;

import com.google.common.collect.Iterators;
import com.google.common.collect.PeekingIterator;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Collection;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;



public class DataReconciliationHelper {

    private DataReconciliationHelper() {}

    public static final long TOTAL_SECONDS_A_DAY = 86400;

    /*
     * This method accepts four lists as inputs.
     * list1 and list2 will be compared for each values.
     * results of comparison will be stored in onlyInList1 and onlyInList2
     * */
    public static <T extends Comparable<? super T>> void compareSortedLists(
            Iterable<T> list1, Iterable<T> list2,
            Collection<T> onlyInList1, Collection<T> onlyInList2) {
        PeekingIterator<T> it1 = Iterators.peekingIterator(list1.iterator());
        PeekingIterator<T> it2 = Iterators.peekingIterator(list2.iterator());
        while (it1.hasNext() && it2.hasNext()) {
            int comp = it1.peek().compareTo(it2.peek());
            if (comp < 0) {
                onlyInList1.add(it1.next());
            } else if (comp > 0) {
                onlyInList2.add(it2.next());
            } else /* comp == 0 */ {
                it1.next();
                it2.next();
            }
        }
        it1.forEachRemaining(onlyInList1::add);
        it2.forEachRemaining(onlyInList2::add);
    }

    public static Instant getInstantForDateTime(String dateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        TemporalAccessor temporalAccessor = formatter.parse(dateTime);
        LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }

    public static long getLongForString(String string) {
        if (string != null && !string.isEmpty()) {
            return Long.parseLong(string);
        }
        return 0L;
    }

    public static Aggregation getPriceDataUpdatedBetweenDatesQuery(Instant dateFrom, Instant dateTo, List<String> idocsListFromSap) {
        Instant startDate = resetFromDateTimeToPreviousDay(dateFrom);
        Instant endDate = resetToDateTimeToMax(dateTo);
        Aggregation agg = newAggregation(
                match(Criteria.where("priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.idocNumber").in(idocsListFromSap)),
                unwind("$priceHierarchies"),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList"),
                match(Criteria.where("priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.lastUpdated").gte(startDate).lt(endDate)),
                match(Criteria.where("priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.idocNumber").in(idocsListFromSap)),
                project().and("$productId").as("productId")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.idocNumber").as("idocNumber")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.lastUpdated").as("lastUpdated")
                        .and("$priceHierarchies.nodeId").as("nodeId")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.conditionTypeSap").as("conditionTypeSap")
                        .and("$priceHierarchies.priceByUnitOfPriceList.unitOfPrice").as("unitOfPrice")
        );
        return agg;
    }

    public static Aggregation getPriceReconDataUpdatedBetweenDatesQuery(List<String> idocsListFromSap) {
        Aggregation agg = newAggregation(
                match(Criteria.where("_id").in(idocsListFromSap)),
                project().and("$idocNumber").as("idocNumber")
                        .and("$createdTimeStamp").as("lastUpdated")
                        .and("$assortmentList.nodeId").as("nodeId")
                        .and("$assortmentList.assortmentListType").as("assortmentListType")
                        .and("$assortmentList.articleNo").as("productId")
        );
        return agg;
    }

    public static Aggregation getFilteredEventsUpdatedQuery(List<String> idocsListFromSap) {

        Aggregation agg = newAggregation(
                match(Criteria.where("_id").in(idocsListFromSap)),
                project().and("$assortmentList").as("assortmentList")

        );
        return agg;
    }


    public static Instant resetFromDateTimeToPreviousDay(Instant dateFrom) {
        long secToDeduct =  dateFrom.getEpochSecond() % TOTAL_SECONDS_A_DAY;
        long newStartSec = (dateFrom.getEpochSecond() - secToDeduct) - TOTAL_SECONDS_A_DAY;
        Instant newDateFrom = Instant.ofEpochSecond(newStartSec);
        return newDateFrom;
    }

    public static Instant resetToDateTimeToMax(Instant dateTo) {
        long secToDeduct = dateTo.getEpochSecond() % TOTAL_SECONDS_A_DAY;
        long newStartSec = dateTo.getEpochSecond() - secToDeduct;
        Instant newToDate = Instant.ofEpochSecond(newStartSec + (TOTAL_SECONDS_A_DAY - 1));
        return newToDate;
    }

}
