package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends PagingAndSortingRepository<Price, String>, MongoRepository<Price, String> {

    Price findByProductId(String productId);

}