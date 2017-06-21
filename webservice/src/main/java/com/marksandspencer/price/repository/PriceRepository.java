package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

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

    @Query(value = "{ productId : { $eq: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1, priceInfoList : { $elemMatch : { validTo : ?2, validFrom : ?3 } } } } }")
	Price findByProductIdAndPriceHierarchyAndStartDateAndEndDate(String productId, PriceHierarchy.HierarchyType priceHierarchy, String startDate, String endDate);

	@Query("{ productId : { $in: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1 } } }")
	List<Price> findByProductIdInAndHierarchyType(List<String> productIds, PriceHierarchy.HierarchyType priceHierarchy);

    @Query("{ productId : { $in: ?0 }, priceHierarchies : { $elemMatch : { hierarchyType : ?1, priceInfoList : { $elemMatch : { validTo : ?2, validFrom : ?3 } } } } }")
    List<Price> findByProductIdInAndPriceHierarchyAndStartDateAndEndDate(List<String> productIds, PriceHierarchy.HierarchyType priceHierarchy, String startDate, String endDate);
}

