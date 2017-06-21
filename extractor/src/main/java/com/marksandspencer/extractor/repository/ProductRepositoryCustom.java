package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Price;

public interface ProductRepositoryCustom {

	void updateHierarchy(final Price price);

	void removePriceHierarchy(final String productId, final String hierarchyType);

}
