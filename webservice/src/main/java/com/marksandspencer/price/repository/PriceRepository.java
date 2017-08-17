package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PriceRepository extends PagingAndSortingRepository<Price, String> {

	Price findByProductId(String productId);

	// This fields part of the query works for local Mongo but not Azure. Use it in console for example of wanted results.
	//, fields = "{priceHierarchies : { $elemMatch : { hierarchyType : ?1 } } }")
	// This query will return a price object that matches the ID and contains a hierarchyType of the given parameter.
	// However we want it to return only the price lists that match the hierarchy.
	// Azure has no support for this type of query and therefore we must do it in Java 8 for now.

	@Query(value = "{ productId : { $eq: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1 } } }")
	Price findByProductIdAndHierarchyType(String productId, PriceHierarchy.HierarchyType priceHierarchy);

	// These are now date objects so need to say new Date(?2)
	// Logic is more complicated
	// if from date later than start and end is later than from date is valid
	// if start later than from date and to date later than start is valid
	/*
    @Query(value = "{ productId : { $eq: ?0 }, " +
			    "priceHierarchies : { $elemMatch : { " +
			        "hierarchyType : ?1, " +
			        "priceInfoList : { $elemMatch : " +
			            "{ $or: [" +
			                "{ validTo : { $gte: new Date( ?2 ) }, validFrom : { $lte: new Date( ?2 ) } }," +
			                "{ validFrom : { $gte: new Date( ?3 ), $lte: new Date( ?2 ) } } " +
		                "] } " +
			        "}" +
			    " } }" +
		    "}")
		    */
	@Query(value = "{ productId : { $eq: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1 } } }")
	Price findByProductIdAndPriceHierarchyAndStartDateAndEndDate(String productId, PriceHierarchy.HierarchyType priceHierarchy, LocalDate startDate, LocalDate endDate);

	@Query("{ productId : { $in: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1 } } }")
	List<Price> findByProductIdInAndHierarchyType(List<String> productIds, PriceHierarchy.HierarchyType priceHierarchy);

//    @Query("{ productId : { $in: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1, priceInfoList : { $elemMatch : { $or: [{ validTo : { $gte: new Date(?2) }, validFrom : {$lte: new Date(?2)} },{validFrom: {$gte:new Date(?3), $lte: new Date(?2)}} ] } } } }}")
	@Query("{ productId : { $in: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1 } } }")
    List<Price> findByProductIdInAndPriceHierarchyAndStartDateAndEndDate(List<String> productIds, PriceHierarchy.HierarchyType priceHierarchy, LocalDate startDate, LocalDate endDate);
}

