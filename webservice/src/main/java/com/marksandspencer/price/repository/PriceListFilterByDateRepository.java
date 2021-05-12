package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.utility.DateUtility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.BooleanOperators;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.skip;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.limit;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.aggregation.ArrayOperators.Filter.filter;
import static org.springframework.data.mongodb.core.aggregation.ComparisonOperators.Eq.valueOf;

@Repository
public class PriceListFilterByDateRepository {

    public static final String NODE_ID = "nodeId";

    public static final String LEVEL = "level";

    public static final String CURRENCY = "currency";

    public static final String VALID_FROM = "validFrom";

    public static final String PRICE_HIERARCHIES = "priceHierarchies";

    @Autowired
    private MongoTemplate mongoTemplate;

    @Value("#{applicationConfig.getCollectionName()}")
    private String collectionName;

    public Page<PriceListingByStartDate> findByNodeIdInAndStartDate(final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
        Date fromDate = DateUtility.getUtilDateFromLocalDate(startDate);
        Date toDate = DateUtility.getUtilDateFromLocalDate(endDate);
        final List<AggregationOperation> unwindAndMatchOperations = getUnwindAndMatchOperationsForNodeIdAndDateRange(nodeId, fromDate, toDate);
        final List<PriceListingByStartDate> priceListingByNodeIdAndDateRange = getPriceInfoListByPage(unwindAndMatchOperations, pageable);
        return new PageImpl<>(priceListingByNodeIdAndDateRange, pageable, 0);
    }

    public Page<PriceListingByStartDate> findByFuturePrice(PriceEnums.AssortmentListTypeTarget assortmentListType, final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
        Date fromDate = DateUtility.getUtilDateFromLocalDate(startDate);
        Date toDate = DateUtility.getUtilDateFromLocalDate(endDate);
        final List<AggregationOperation> unwindAndMatchOperations = getUnwindAndMatchOperationsForFuturePrice(assortmentListType.value(), nodeId, fromDate, toDate);
        final List<PriceListingByStartDate> priceListingByNodeIdAndDateRange = getFuturePriceByPage(unwindAndMatchOperations, pageable);
        return new PageImpl<>(priceListingByNodeIdAndDateRange, pageable, 0);
    }

    private List<PriceListingByStartDate> getPriceInfoListByPage(List<AggregationOperation> unwindAndMatchOperations, Pageable pageable) {
        List<AggregationOperation> operations = new ArrayList<>(unwindAndMatchOperations);
        operations.add(project()
                .and("$nodeId").as(NODE_ID)
                .and("$level").as(LEVEL)
                .and("$currency").as(CURRENCY)
                .and("$vkp0AndVka0PriceInfoList.validFrom").as(VALID_FROM)
                .and("$vkp0AndVka0PriceInfoList.validTo").as("validTo")
                .and("$vkp0AndVka0PriceInfoList.conditionType").as("conditionType")
                .and("$vkp0AndVka0PriceInfoList.markdownIndicator").as("markdownIndicator")
                .and("$vkp0AndVka0PriceInfoList.amount").as("amount"));
        int noOfRecordsPerPage = pageable.getPageSize();
        int requestedPageNumber = pageable.getPageNumber();
        int noOfRecordsToSkip = requestedPageNumber * noOfRecordsPerPage;
        operations.add(skip(Long.valueOf(noOfRecordsToSkip)));
        operations.add(limit(noOfRecordsPerPage));
        return mongoTemplate.aggregate(newAggregation(operations), collectionName, PriceListingByStartDate.class).getMappedResults();
    }

    private List<PriceListingByStartDate> getFuturePriceByPage(List<AggregationOperation> unwindAndMatchOperations, Pageable pageable) {
        List<AggregationOperation> operations = new ArrayList<>(unwindAndMatchOperations);
        operations.add(project()
                .and("$nodeId").as(NODE_ID)
                .and("$level").as(LEVEL)
                .and("$currency").as(CURRENCY)
                .and("$mergedPriceInfoList.validFrom").as(VALID_FROM)
                .and("$mergedPriceInfoList.validTo").as("validTo")
                .and("$mergedPriceInfoList.conditionType").as("conditionType")
                .and("$mergedPriceInfoList.markdownIndicator").as("markdownIndicator")
                .and("$mergedPriceInfoList.amount").as("amount"));
        int noOfRecordsPerPage = pageable.getPageSize();
        int requestedPageNumber = pageable.getPageNumber();
        int noOfRecordsToSkip = requestedPageNumber * noOfRecordsPerPage;
        operations.add(skip(Long.valueOf(noOfRecordsToSkip)));
        operations.add(limit(noOfRecordsPerPage));
        return mongoTemplate.aggregate(newAggregation(operations), collectionName, PriceListingByStartDate.class).getMappedResults();
    }

    private List<AggregationOperation> getUnwindAndMatchOperationsForNodeIdAndDateRange(String nodeId, Date startDate, Date endDate) {

        return Arrays.asList(
                match(Criteria.where(PRICE_HIERARCHIES).elemMatch(Criteria.where(NODE_ID).is(nodeId)
                        .orOperator(Criteria.where("priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList").elemMatch(Criteria.where(VALID_FROM).gte(startDate).lte(endDate)),
                                Criteria.where("priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList").elemMatch(Criteria.where(VALID_FROM).gte(startDate).lte(endDate))))),
                project().and(filter(PRICE_HIERARCHIES).as("priceHierarchy")
                                .by(valueOf("priceHierarchy.nodeId").equalToValue(nodeId)))
                        .as(PRICE_HIERARCHIES),
                unwind("$priceHierarchies"),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                project().and("$priceHierarchies.nodeId").as(NODE_ID)
                        .and("$priceHierarchies.level").as(LEVEL)
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency").as(CURRENCY)
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList")
                        .concatArrays("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList")
                        .as("vkp0AndVka0PriceInfoList"),
                project().and("$nodeId").as(NODE_ID)
                        .and("$level").as(LEVEL)
                        .and("$currency").as(CURRENCY)
                        .and(filter("$vkp0AndVka0PriceInfoList")
                                .as("vkp0AndVka0PriceInfo")
                                .by(BooleanOperators.And.and(
                                        ComparisonOperators.Gte.valueOf("vkp0AndVka0PriceInfo.validFrom").greaterThanEqualToValue(startDate),
                                        ComparisonOperators.Lte.valueOf("vkp0AndVka0PriceInfo.validFrom").lessThanEqualToValue(endDate))))
                        .as("vkp0AndVka0PriceInfoList"),
                unwind("vkp0AndVka0PriceInfoList")
        );
    }
//                        .(Criteria.where("assortmentListType").is(assortmentListType))

    private List<AggregationOperation> getUnwindAndMatchOperationsForFuturePrice(String assortmentListType, String nodeId, Date startDate, Date endDate) {

        return Arrays.asList(
                match(Criteria.where("assortmentListType").is(assortmentListType).andOperator(
                        Criteria.where(PRICE_HIERARCHIES).elemMatch(
                                Criteria.where(NODE_ID).is(nodeId).andOperator
                                        (Criteria.where("priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList").elemMatch(
                                Criteria.where(VALID_FROM).gte(startDate).lte(endDate)
                        )
                                        )))),
                project().and(filter(PRICE_HIERARCHIES).as("priceHierarchy")
                        .by(valueOf("priceHierarchy.nodeId").equalToValue(nodeId)))
                        .as(PRICE_HIERARCHIES),
                unwind("$priceHierarchies"),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                project().and("$priceHierarchies.nodeId").as(NODE_ID)
                        .and("$priceHierarchies.level").as(LEVEL)
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency").as(CURRENCY)
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList")
                        .as("mergedPriceInfoList"),
                project().and("$nodeId").as(NODE_ID)
                        .and("$level").as(LEVEL)
                        .and("$currency").as(CURRENCY)
                        .and(filter("$mergedPriceInfoList")
                                .as("mergedPriceInfo")
                                .by(BooleanOperators.And.and(
                                        ComparisonOperators.Gte.valueOf("mergedPriceInfo.validFrom").greaterThanEqualToValue(startDate),
                                        ComparisonOperators.Lte.valueOf("mergedPriceInfo.validFrom").lessThanEqualToValue(endDate))))
                        .as("mergedPriceInfoList"),
                unwind("mergedPriceInfoList")
        );
    }

}