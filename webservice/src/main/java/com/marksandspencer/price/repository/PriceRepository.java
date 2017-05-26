package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.Price;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends PagingAndSortingRepository<Price, String> {

	Price findByPriceId(String priceId);

//	Price findByPriceIdAndPriceHierarchy(String priceId, String priceHierarchy);
}
