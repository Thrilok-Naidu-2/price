package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.Price;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends PagingAndSortingRepository<Price, String> {

	Price findByArticleNo(String articleNo);

//	Price findByArticleNoAndPriceHierarchy(String articleNo, String priceHierarchy);

    //	Price findByArticleNoAndStartDateAndEndateAndPriceHierarchy(String articleNo, String startDate, String endDate, String priceHierarchy);
}
