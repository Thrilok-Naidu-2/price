package com.marksandspencer.processor.repository;

import com.marksandspencer.processor.domain.persistence.Price;

public interface PriceRepositoryCustom {

    void updateHierarchy(final Price price);

    void removePriceHierarchy(final String productId, final String hierarchyType);

}
