package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.PriceListingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;


@Component
public class PriceListFilterByDateImpl implements PriceListFilterByDate {
    @Autowired
    MongoTemplate mongoTemplate;


    @Value("#{applicationConfig.getCollectionName()}")
    private String collectionName;

    @Override
    public List<PriceListingResponse> findBynodeIdInAndStartDate(final String nodeId, final LocalDate startDate) {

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
                        .as("vkp0Andvka0"),
                unwind("vkp0Andvka0"),
                match(Criteria.where("vkp0Andvka0.validFrom").gte(date)),
                project().and("$nodeId").as("nodeId")
                        .and("$level").as("level")
                        .and("$currency").as("currency")
                        .and("$vkp0Andvka0").as("priceInfo"),
                limit(100)
        );
        AggregationResults<PriceListingResponse> result = mongoTemplate.aggregate(agg, collectionName, PriceListingResponse.class);
        List<PriceListingResponse> listingResponse = result.getMappedResults();
        System.out.println("==========result =====" + listingResponse.size());

        return listingResponse;

    }

}
