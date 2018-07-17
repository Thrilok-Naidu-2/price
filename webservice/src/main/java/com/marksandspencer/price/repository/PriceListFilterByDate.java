package com.marksandspencer.price.repository;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.sort;

import com.marksandspencer.price.domain.RetailPrice;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import static com.mongodb.client.model.Aggregates.addFields;
import com.mongodb.client.model.Field;
import com.mongodb.DBObject;

import com.marksandspencer.price.domain.PriceListingResponse;

import java.time.LocalDate;
import java.util.List;
import com.marksandspencer.price.domain.newtask.NewPrice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.repository.PagingAndSortingRepository;


public interface PriceListFilterByDate extends PagingAndSortingRepository<NewPrice, String> {

    @Autowired
    MongoTemplate mongoTemplate;

    public List<PriceListingResponse> findBynodeIdInAndStartDate(final String nodeId, final LocalDate startDate) {

        Aggregation agg = newAggregation(
                unwind("$priceHierarchies"),
                match(Criteria.where("priceHierarchies.nodeId").is("21")),
        unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                addFields(new Field<Object>("vkp0AndVka0PriceInfoList",ArrayOperators.ConcatArrays.arrayOf("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList").concat("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList"))),
        unwind("vkp0AndVka0PriceInfoList"),
                match(Criteria.where("vkp0AndVka0PriceInfoList.validFrom").gte(("2016-08-07T00:00:00.000Z"))),
        project("_id","priceInfo","nodeId","level","currency")
        );


        //Convert the aggregation result into a List
        AggregationResults<DBObject> result = mongoTemplate.aggregate(agg, com.marksandspencer.price.domain.PriceListingResponse.class, DBObject.class);
        return result;


}




