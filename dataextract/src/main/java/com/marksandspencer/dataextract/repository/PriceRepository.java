package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceRepository extends MongoRepository<Price, String> {
	//@Query(value = "{ $and:[{priceHierarchies : {$elemMatch : {level : ?1}}}, {priceHierarchies : {$elemMatch :{nodeId : ?0}}}]}")

	//"" +
	@Query(value = "{$and:[{priceHierarchies : {$elemMatch : {level : \'PriceList\'}}}, {priceHierarchies : {$elemMatch :{nodeId : ?0}}}, {priceHierarchies : {$elemMatch :{nodeId : ?1}}}]}")
	List<Price> findByLevelAndNodeId(String nodeId, String level);

}
