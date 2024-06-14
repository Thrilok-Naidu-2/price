package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PriceRepository extends MongoRepository<Price, String> {

    Optional<Price> findByProductId(final String productId);

}
