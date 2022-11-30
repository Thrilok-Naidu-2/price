package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends MongoRepository<Price, String> {

	@Query(value = "{ productId : { $eq: ?0 }, priceHierarchies : { $elemMatch : { nodeId : ?1 } } }")
	Price findByProductIdAndHierarchyType(String productId, String nodeId);
}
