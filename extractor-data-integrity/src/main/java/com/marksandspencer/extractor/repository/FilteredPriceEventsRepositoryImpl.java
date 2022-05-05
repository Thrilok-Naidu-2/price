package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import com.marksandspencer.extractor.domain.persistence.price.PriceReconciliationData;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import java.time.Instant;
import java.util.List;


public class FilteredPriceEventsRepositoryImpl implements FilteredPriceEventsDistinct {

    private final MongoTemplate mongoTemplate;

    public FilteredPriceEventsRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<PriceQueryResultSet> getFilteredPriceEventsUpdatedBetweenDatesQuery(List<String> idocsListFromSap) {
        AggregationResults<PriceQueryResultSet> groupResults
                = mongoTemplate.aggregate(DataReconciliationHelper.getFilteredEventsUpdatedBetweenDatesQuery(idocsListFromSap), FilteredPriceEvent.class, PriceQueryResultSet.class);
        List<PriceQueryResultSet> result = groupResults.getMappedResults();
        return result;
    }

}
