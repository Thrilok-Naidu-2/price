package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import java.util.List;


public class FilteredPriceEventsRepositoryImpl implements FilteredPriceEventsDistinct {

    private final MongoTemplate mongoTemplate;

    public FilteredPriceEventsRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<FilteredPriceEvent> getFilteredPriceEventsQuery(List<String> idocsListFromSap) {
        AggregationResults<FilteredPriceEvent> groupResults
                = mongoTemplate.aggregate(DataReconciliationHelper.getFilteredEventsUpdatedQuery(idocsListFromSap), FilteredPriceEvent.class, FilteredPriceEvent.class);
        List<FilteredPriceEvent> result = groupResults.getMappedResults();
       System.out.println("size" + result.size());
        return result;
    }

}
