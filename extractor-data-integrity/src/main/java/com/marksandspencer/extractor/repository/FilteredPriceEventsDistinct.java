package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;

import java.time.Instant;
import java.util.List;

public interface FilteredPriceEventsDistinct {
    List<PriceQueryResultSet> getFilteredPriceEventsUpdatedBetweenDatesQuery(List<String> idocsListFromSap);
}
