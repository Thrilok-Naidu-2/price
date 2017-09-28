package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends MongoRepository<Price, String> {

	Price findByProductId(final String productId);

	@Query(value = "{ productId : { $eq: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1 } } }")
	Price findByProductIdAndHierarchyType(String productId, String priceHierarchy);
}
