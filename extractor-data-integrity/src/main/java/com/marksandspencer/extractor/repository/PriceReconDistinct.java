package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.projection.FilteredEventsQueryResultSet;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;

import java.time.Instant;
import java.util.List;

public interface PriceReconDistinct {
    List<PriceQueryResultSet> getPriceReconDataUpdatedBetweenDatesQuery(Instant dateFrom, Instant dateTo, List<String> idocsListFromSap);

    List<FilteredEventsQueryResultSet> getPriceEventReconDataUpdatedBetweenDatesQuery(Instant dateFrom, Instant dateTo, List<String> idocsListFromSap);
}
