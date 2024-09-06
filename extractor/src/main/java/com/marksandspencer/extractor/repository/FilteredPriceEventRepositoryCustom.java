package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;

public interface FilteredPriceEventRepositoryCustom {

    void updateAssortmentList(final FilteredPriceEvents filteredPriceEvent);
}
