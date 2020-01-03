package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.PriceMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceDataIntegrityRepository extends MongoRepository<PriceMetadata, String> {
    PriceMetadata findByIdocNumber(String idocNumber);
}
