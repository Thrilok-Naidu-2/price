package com.marksandspencer.price.repository;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;


import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import com.mongodb.DBObject;

import com.marksandspencer.price.domain.PriceListingResponse;

import java.time.LocalDate;
import java.util.List;
import com.marksandspencer.price.domain.newtask.NewPrice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class PriceListFilterByDateImpl implements PriceListFilterByDate{
    @Autowired
    MongoTemplate mongoTemplate;

    @Override
    public List<PriceListingResponse> findBynodeIdInAndStartDate(final String nodeId, final LocalDate startDate)
    {
        System.out.println("in rep impl ============== ");

        Aggregation agg = newAggregation(
                unwind("$priceHierarchies"),
                match(Criteria.where("priceHierarchies.nodeId").is(nodeId)),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                Aggregation.project().and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList")
                        .concatArrays("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList")
                        .as("vkp0AndVka0PriceInfoList"),
                unwind("vkp0AndVka0PriceInfoList"),
                match(Criteria.where("vkp0AndVka0PriceInfoList.validFrom").gte(startDate)),
                project().andExpression("_id").as("productId")
                        .andExpression("$vkp0AndVka0PriceInfoList").as("priceInfo")
                        .andExpression("$priceHierarchies.nodeId").as("nodeId")
                        .andExpression("$priceHierarchies.level").as("level")
                        .andExpression("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency").as("currency")

        );   //Convert the aggregation result into a List
                AggregationResults< PriceListingResponse> result = mongoTemplate.aggregate(agg, "Price_v15", PriceListingResponse.class);
        List<PriceListingResponse> listingResponse = result.getMappedResults();
        System.out.println("==========result ====="+listingResponse.size());

        return listingResponse;

    }

}
