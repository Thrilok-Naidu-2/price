package com.marksandspencer.stackTest.repository;

import com.marksandspencer.stackTest.domain.PricePlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceRepository extends MongoRepository<PricePlaceholder, String> {
}
