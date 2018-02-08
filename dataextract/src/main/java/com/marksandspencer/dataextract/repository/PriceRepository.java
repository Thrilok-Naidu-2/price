package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PriceRepository extends MongoRepository<Price, String> {

	@Query(value =
			"{ $or:["
					+ "{$and:["
					+ "{priceHierarchies : {$elemMatch : {level : \'PriceList\'}}}, "
					+ "{priceHierarchies : {$elemMatch : {nodeId : ?0,  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}},"
					+ "{priceHierarchies : {$elemMatch : {nodeId : ?1,  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
					+ "]},"
					+ "{$and:["
					+ "{priceHierarchies : {$elemMatch : {level : \'Store\'}}}, "
					+ "{priceHierarchies : {$elemMatch : {nodeId : {$in :  ?3 },  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
					+ "]}"
					+ "]}")
	List<Price> findBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores);


}
