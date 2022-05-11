package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;

import java.util.List;

public interface FilteredPriceEventsDistinct {
    List<FilteredPriceEvent> getFilteredPriceEventsQuery(List<String> idocsListFromSap);
}
