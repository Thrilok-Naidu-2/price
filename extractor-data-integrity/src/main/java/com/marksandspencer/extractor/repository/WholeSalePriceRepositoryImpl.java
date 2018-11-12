package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.price.WholeSalePrice;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import java.time.Instant;
import java.util.List;

public class WholeSalePriceRepositoryImpl implements PriceRepositoryDistinct {

    private final MongoTemplate mongoTemplate;

    public WholeSalePriceRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<PriceQueryResultSet> getPriceDataUpdatedBetweenDates(Instant dateFrom, Instant dateTo, List<String> idocsListFromSap) {
        //Convert the aggregation result into a List
        AggregationResults<PriceQueryResultSet> groupResults
                = mongoTemplate.aggregate(DataReconciliationHelper.getPriceDataUpdatedBetweenDatesQuery(dateFrom, dateTo, idocsListFromSap), WholeSalePrice.class, PriceQueryResultSet.class);
        List<PriceQueryResultSet> result = groupResults.getMappedResults();
        return result;
    }
}
