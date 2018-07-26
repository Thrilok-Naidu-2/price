package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.PriceListingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Repository;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.skip;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.limit;

@Repository
public class PriceListFilterByDateRepository {

    @Autowired
    MongoTemplate mongoTemplate;

    public String vkp0AndVka0PriceInfoList = "vkp0AndVka0PriceInfoList";

    @Value("#{applicationConfig.getCollectionName()}")
    private String collectionName;

    public Page<PriceListingResponse> findBynodeIdInAndStartDate(final String nodeId, final LocalDate startDate, final Pageable pageable) {


        final Date date = Date.from(startDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        Aggregation agg = newAggregation(
                unwind("$priceHierarchies"),
                match(Criteria.where("priceHierarchies.nodeId").is(nodeId)),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                project().and("$priceHierarchies.nodeId").as("nodeId")
                        .and("$priceHierarchies.level").as("level")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency").as("currency")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList")
                        .concatArrays("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList")
                        .as(vkp0AndVka0PriceInfoList),
                unwind(vkp0AndVka0PriceInfoList),
                match(Criteria.where("vkp0AndVka0PriceInfoList.validFrom").gte(date)),
                project().and("$nodeId").as("nodeId")
                        .and("$level").as("level")
                        .and("$currency").as("currency")
                        .and(vkp0AndVka0PriceInfoList).as("priceInfo"),
                skip(Long.valueOf(pageable.getPageNumber() * pageable.getPageSize())),
                limit(pageable.getPageSize())
        );

        final List<PriceListingResponse> results = mongoTemplate.aggregate(agg, collectionName, PriceListingResponse.class).getMappedResults();

        return new PageImpl<PriceListingResponse>(results, pageable, getCount(nodeId, startDate));
    }

    public long getCount(final String nodeId, final LocalDate startDate) {
        final Date date = Date.from(startDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        Aggregation aggCount = newAggregation(
                unwind("$priceHierarchies"),
                match(Criteria.where("priceHierarchies.nodeId").is(nodeId)),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                project().and("$priceHierarchies.nodeId").as("nodeId")
                        .and("$priceHierarchies.level").as("level")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency").as("currency")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList")
                        .concatArrays("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList")
                        .as(vkp0AndVka0PriceInfoList),
                unwind(vkp0AndVka0PriceInfoList),
                match(Criteria.where("vkp0AndVka0PriceInfoList.validFrom").gte(date))
        );

        final long count = mongoTemplate.aggregate(aggCount, collectionName, PriceListingResponse.class).getMappedResults().toArray().length;

        return count;
    }
}