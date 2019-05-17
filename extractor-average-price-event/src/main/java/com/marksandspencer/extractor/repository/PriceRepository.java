package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.RetailPrice;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends PagingAndSortingRepository<RetailPrice, String> {

	RetailPrice findByProductId(String productId);

}