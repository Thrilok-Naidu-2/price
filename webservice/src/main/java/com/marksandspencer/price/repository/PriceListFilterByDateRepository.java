package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.utils.datetime.DateUtils;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.count;

@Repository
public class PriceListFilterByDateRepository {


    @Autowired
    MongoTemplate mongoTemplate;

    @Value("#{applicationConfig.getCollectionName()}")
    private String collectionName;

    public Page<PriceListingByStartDate> findBynodeIdInAndStartDate(final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
        Instant validFromDate = DateUtils.parseLocalDateToInstant(startDate);
        final Instant end = DateUtils.parseLocalDateToInstant(endDate);
        int documentsFound = 0;
        final List<PriceListingByStartDate> priceInfoList = new ArrayList<PriceListingByStartDate>();
        final int requestedStartDocumentIndex = pageable.getPageSize() * pageable.getPageNumber();
        while (!validFromDate.isAfter(end) && documentsFound < requestedStartDocumentIndex) {
            final List<AggregationOperation> unwindAndMatchOperations = getUnwindAndMatchOperations(nodeId,
                    Date.from(validFromDate));

            final List<PriceListingByStartDate> priceListingByStartDate = getPriceInfoList(unwindAndMatchOperations);
            documentsFound += priceListingByStartDate.size();
            priceInfoList.addAll(priceListingByStartDate);
            validFromDate = validFromDate.plus(1, ChronoUnit.DAYS);
            System.out.println(validFromDate);

        }
        final int size = Math.min((pageable.getPageSize() * (pageable.getPageNumber() + 1)), documentsFound);
        final List<PriceListingByStartDate> ret = requestedStartDocumentIndex > documentsFound ? new ArrayList<>() : priceInfoList.subList(requestedStartDocumentIndex, size - 1);
        return new PageImpl<>(ret, pageable, 0);
    }

    private List<PriceListingByStartDate> getPriceInfoList(List<AggregationOperation> unwindAndMatchOperations) {
        List<AggregationOperation> operations = new ArrayList<>(unwindAndMatchOperations);
        operations.add(project().and("$nodeId").as("nodeId")
                .and("$level").as("level")
                .and("$currency").as("currency")
                .and("$vkp0AndVka0PriceInfoList.validFrom").as("validFrom")
                .and("$vkp0AndVka0PriceInfoList.validTo").as("validTo")
                .and("$vkp0AndVka0PriceInfoList.conditionType").as("conditionType")
                .and("$vkp0AndVka0PriceInfoList.markdownIndicator").as("markdownIndicator")
                .and("$vkp0AndVka0PriceInfoList.amount").as("amount"));
        //operations.add(skip(Long.valueOf(pageable.getPageNumber() * pageable.getPageSize())));
        //operations.add(limit(size));
        return mongoTemplate.aggregate(newAggregation(operations), collectionName, PriceListingByStartDate.class).getMappedResults();
    }

    private long getTotalCount(List<AggregationOperation> unwindAndMatchOperations) {
        List<AggregationOperation> operations = new ArrayList<>(unwindAndMatchOperations);
        operations.add(count().as("count"));
        Document document = mongoTemplate.aggregate(newAggregation(operations), collectionName, Document.class).getUniqueMappedResult();
        Long count = Long.parseLong(document.get("count").toString());
        return count;
    }

    private List<AggregationOperation> getUnwindAndMatchOperations(String nodeId, Date date) {

        return Arrays.asList(
                match(Criteria.where("priceHierarchies").elemMatch(Criteria.where("nodeId").is(nodeId).orOperator(
                        Criteria.where("priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList.validFrom").is(date),
                        Criteria.where("priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList.validFrom").is(date)
                ))),
                unwind("$priceHierarchies"),
                match(Criteria.where("priceHierarchies.nodeId").is(nodeId)),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                project().and("$priceHierarchies.nodeId").as("nodeId")
                        .and("$priceHierarchies.level").as("level")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency").as("currency")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList")
                        .concatArrays("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList")
                        .as("vkp0AndVka0PriceInfoList"),
                unwind("vkp0AndVka0PriceInfoList"),
                match(Criteria.where("vkp0AndVka0PriceInfoList.validFrom").is(date))
        );
    }
}