package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.price.PriceReconciliationData;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import java.time.Instant;
import java.util.List;


public class PriceReconRepositoryImpl implements PriceReconDistinct {

    private final MongoTemplate mongoTemplate;

    public PriceReconRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<PriceQueryResultSet> getPriceReconDataUpdatedBetweenDatesQuery(Instant dateFrom, Instant dateTo, List<String> idocsListFromSap) {
        AggregationResults<PriceQueryResultSet> groupResults
                = mongoTemplate.aggregate(DataReconciliationHelper.getPriceReconDataUpdatedBetweenDatesQuery(dateFrom, dateTo, idocsListFromSap), PriceReconciliationData.class, PriceQueryResultSet.class);
        List<PriceQueryResultSet> result = groupResults.getMappedResults();
        return result;
    }


}
