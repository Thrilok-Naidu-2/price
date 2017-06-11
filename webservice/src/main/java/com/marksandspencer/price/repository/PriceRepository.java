package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.Price;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceRepository extends PagingAndSortingRepository<Price, String> {

	Price findByProductId(String productId);

	Price findByProductIdAndPriceHierarchy(String productId, String priceHierarchy);

    @Query("{ productId : { $eq: ?0 }, priceHierarchy : { $eq: ?1 } , priceInfoList.validFrom : { $eq: ?2 }, priceInfoList.validTo : { $eq: ?3 } }")
	Price findByProductIdAndPriceHierarchyAndStartDateAndEndate(String productId, String priceHierarchy, String startDate, String endDate);

	List<Price> findByProductIdInAndPriceHierarchy(List<String> productIds, String priceHierarchy);

    @Query("{ productId : { $in: ?0 }, priceHierarchy : { $eq: ?1 },  priceInfoList.validFrom : {  $eq: ?2 }, priceInfoList.validTo : { $eq: ?3 } }")
    List<Price> findByProductIdInAndPriceHierarchyAndStartDateAndEndate(List<String> productIds, String priceHierarchy, String startDate, String endDate);
}

