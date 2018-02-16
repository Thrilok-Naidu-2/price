package com.marksandspencer.stacktest.repository;

import com.marksandspencer.stacktest.domain.PricePlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends MongoRepository<PricePlaceholder, String> {
}
