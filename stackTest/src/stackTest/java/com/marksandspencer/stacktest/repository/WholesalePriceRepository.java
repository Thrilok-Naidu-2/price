package com.marksandspencer.stacktest.repository;

import com.marksandspencer.stacktest.domain.PricePlaceholder;
import com.marksandspencer.stacktest.domain.WholesalePricePlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WholesalePriceRepository extends MongoRepository<WholesalePricePlaceholder, String> {
}
