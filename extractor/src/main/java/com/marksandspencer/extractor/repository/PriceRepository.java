package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends MongoRepository<Price, String> {
	 Price findByArticleNo(String articleNo);
}
