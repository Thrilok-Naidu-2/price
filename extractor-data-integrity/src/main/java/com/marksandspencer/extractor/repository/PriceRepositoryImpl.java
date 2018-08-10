package com.marksandspencer.extractor.repository;



import com.marksandspencer.extractor.domain.persistence.price.Price;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;

import java.time.Instant;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;


public class PriceRepositoryImpl implements PriceRepositoryDistinct {

    private final MongoTemplate mongoTemplate;

    public PriceRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Value("${spring.data.mongodb.priceCollectionName}")
    private String collectionName;

    @Override
    public List<PriceQueryResultSet> findintegritydataBetweenDates(Instant dateFrom, Instant dateTo) {
        /*Aggregation agg = newAggregation(
                match(Criteria.where("lastUpdated").gte(dateFrom)
                        .lt(dateTo))

        );*/

        Aggregation agg = newAggregation(
                unwind("$priceHierarchies"),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList"),
                match(Criteria.where("priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.lastUpdated").gte(dateFrom).lt(dateTo)),
                project().and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.idocNumber").as("idocNumber")
                .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.lastUpdated").as("lastUpdated")
                .and("$priceHierarchies.nodeId").as("nodeId")
                .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.conditionTypeSap").as("conditionTypeSap")
                .and("$priceHierarchies.priceByUnitOfPriceList.unitOfPrice").as("unitOfPrice")
                );

        //Convert the aggregation result into a List
        AggregationResults<PriceQueryResultSet> groupResults
                = mongoTemplate.aggregate(agg, Price.class, PriceQueryResultSet.class);
        List<PriceQueryResultSet> result = groupResults.getMappedResults();


        return result;
    }
}
