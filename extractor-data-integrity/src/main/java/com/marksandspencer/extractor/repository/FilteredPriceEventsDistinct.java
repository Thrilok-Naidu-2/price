package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;

import java.time.Instant;
import java.util.List;

public interface FilteredPriceEventsDistinct {
    List<FilteredPriceEvent> getFilteredPriceEventsQuery(List<String> idocsListFromSap);
}
