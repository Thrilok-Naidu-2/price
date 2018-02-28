package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.domain.WholesalePrice;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PriceRepository extends MongoRepository<Price, String> {

	/**
	@Query(value =
			"{ $and:["
					+ "{$and:["
						+ "{priceHierarchies : {$elemMatch : {level : \'ORGANISATION\'}}}, "
						+ "{priceHierarchies : {$elemMatch : {nodeId : ?0,  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
					+ "]},"
					+ "{ $or:["
						+ "{$and:["
							+ "{priceHierarchies : {$elemMatch : {level : \'PRICELIST\'}}}, "
							+ "{priceHierarchies : {$elemMatch : {nodeId : ?1,  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
						+ "]},"
					+ "{$and:["
						+ "{priceHierarchies : {$elemMatch : {level : \'STORE\'}}}, "
						+ "{priceHierarchies : {$elemMatch : {nodeId : {$in :  ?3 },  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
					+ "]}"
					+ "]}"
					+ "]}")
	List<RetailPrice> findRetailPriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores); **/

	@Query(value =
			"{ $and:["
						+ "{priceHierarchies : {$elemMatch : {level : \'ORGANISATION\'}}}, "
						+ "{priceHierarchies : {$elemMatch : {nodeId : ?0,  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
			+ "]},"
			+"{$and:["
						+ "{priceHierarchies : {$elemMatch : {level : \'PRICELIST\'}}}, "
						+ "{priceHierarchies : {$elemMatch : {nodeId : ?1,  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
			+ "]}")
	List<RetailPrice> findRetailPriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores);


	@Query(value =
			"{ $and:["
					+ "{$and:["
						+ "{priceHierarchies : {$elemMatch : {level : \'ORGANISATION\'}}}, "
						+ "{priceHierarchies : {$elemMatch : {nodeId : ?0,  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
					+ "]},"
					+ "{ $or:["
						+ "{$and:["
							+ "{priceHierarchies : {$elemMatch : {level : \'PRICELIST\'}}}, "
							+ "{priceHierarchies : {$elemMatch : {nodeId : ?1,  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
					+ "]},"
					+ "{$and:["
						+ "{priceHierarchies : {$elemMatch : {level : \'STORE\'}}}, "
						+ "{priceHierarchies : {$elemMatch : {nodeId : {$in :  ?3 },  priceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}"
					+ "]}"
					+ "]}"
					+ "]}")
	List<WholesalePrice> findWholesalePriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores);
}
